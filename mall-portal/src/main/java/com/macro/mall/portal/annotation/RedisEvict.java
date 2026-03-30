package com.macro.mall.portal.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RedisEvict {
    /** 缓存key前缀（和@RedisCache的keyPrefix保持一致） */
    String keyPrefix() default "";

    /** 缓存key的spel表达式 */
    String[] key() default {};
}