package com.macro.mall.portal.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD) // 作用在方法上
@Retention(RetentionPolicy.RUNTIME) // 运行时生效
public @interface RedisCache {
    /** 缓存key的前缀（必填） */
    String keyPrefix() default "";

    /** 缓存key的spel表达式，例如：#id 、 #user.id */
    String[] key() default {};

    /** 缓存过期时间（秒），默认30分钟 */
    long expire() default 1800;

}
