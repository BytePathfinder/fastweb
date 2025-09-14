package com.company.fastweb.core.tenant.annotation;

import java.lang.annotation.*;

/**
 * 租户注解
 * 用于标记方法是否需要租户过滤或指定特定租户
 *
 * @author FastWeb
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Tenant {

    /**
     * 指定租户ID
     * 如果指定，则在方法执行期间切换到该租户
     */
    String value() default "";

    /**
     * 是否忽略租户过滤
     * 如果为true，则在方法执行期间忽略租户过滤
     */
    boolean ignore() default false;

    /**
     * 是否强制租户校验
     * 如果为true，则必须存在租户上下文才能执行方法
     */
    boolean required() default false;
}