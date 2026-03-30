package com.macro.mall.portal.component;

import com.macro.mall.common.log.WebLogAspect;
import com.macro.mall.portal.annotation.RedisCache;
import com.macro.mall.portal.annotation.RedisEvict;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import com.macro.mall.common.service.RedisService;

@Aspect
@Component
public class RedisCacheAspect {
    private static final Logger LOGGER = LoggerFactory.getLogger(RedisCacheAspect.class);

    private final RedisService redisService;
    public RedisCacheAspect(RedisService redisService) {
        this.redisService = redisService;
    }

    private final ExpressionParser parser = new SpelExpressionParser();

    @Around("@annotation(com.macro.mall.portal.annotation.RedisCache)") // 替换为你的注解路径
    public Object cacheAround(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        RedisCache redisCache = signature.getMethod().getAnnotation(RedisCache.class);

        // 生成 KEY
        String finalKey = buildKey(redisCache.keyPrefix(), redisCache.key(), joinPoint);

        // 查询缓存
        Object cacheValue = redisService.get(finalKey);
        if (cacheValue != null) {
            return cacheValue;
        }

        // 执行方法
        Object result = joinPoint.proceed();

        // 放入缓存
        if (result != null) {
            redisService.set(finalKey, result, redisCache.expire());
        }

        return result;
    }

    // ===================== 拼接 KEY（数组 → : 分割 → 1个KEY） =====================
    private String buildKey(String prefix, String[] spels, ProceedingJoinPoint joinPoint) {
        if (spels == null || spels.length == 0) {
            return prefix;
        }

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] paramNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        StandardEvaluationContext context = new StandardEvaluationContext();
        for (int i = 0; i < paramNames.length; i++) {
            context.setVariable(paramNames[i], args[i]);
        }

        StringBuilder sb = new StringBuilder(prefix);
        for (String spel : spels) {
            Object val = parser.parseExpression(spel).getValue(context);
            sb.append(val == null ? "" : val).append(":");
        }

        // 删掉最后一个冒号
        if (!sb.isEmpty() && sb.charAt(sb.length() - 1) == ':') {
            sb.deleteCharAt(sb.length() - 1);
        }

        return sb.toString();
    }
    @Around("@annotation(com.macro.mall.portal.annotation.RedisEvict)")
    public Object evictAround(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        RedisEvict anno = signature.getMethod().getAnnotation(RedisEvict.class);

        // 先生成KEY
        String key = buildKey(anno.keyPrefix(), anno.key(), joinPoint);

        // 执行业务方法
        Object result = joinPoint.proceed();

        // 删除缓存
        redisService.del(key);

        return result;
    }

}
