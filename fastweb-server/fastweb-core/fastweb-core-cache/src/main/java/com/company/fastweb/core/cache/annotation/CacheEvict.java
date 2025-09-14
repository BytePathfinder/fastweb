package com.company.fastweb.core.cache.annotation;

import java.lang.annotation.*;

/**
 * 缓存失效注解
 * 用于方法执行后清除相关缓存
 *
 * @author FastWeb
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CacheEvict {

    /**
     * 缓存名称
     */
    String[] value() default {};

    /**
     * 缓存键，支持 SpEL 表达式
     */
    String key() default "";

    /**
     * 缓存键模式，支持通配符
     */
    String pattern() default "";

    /**
     * 是否清空所有缓存
     */
    boolean allEntries() default false;

    /**
     * 在方法执行前清除缓存
     */
    boolean beforeInvocation() default false;

    /**
     * 条件，支持 SpEL 表达式
     */
    String condition() default "";

    /**
     * 排除条件，支持 SpEL 表达式
     */
    String unless() default "";
}