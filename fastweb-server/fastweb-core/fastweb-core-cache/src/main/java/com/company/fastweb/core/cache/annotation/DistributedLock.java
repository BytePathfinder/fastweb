package com.company.fastweb.core.cache.annotation;

import java.lang.annotation.*;

/**
 * 分布式锁注解
 * 基于 Redis 实现的分布式锁
 *
 * @author FastWeb
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DistributedLock {

    /**
     * 锁的键，支持 SpEL 表达式
     */
    String key();

    /**
     * 锁的超时时间（秒），默认30秒
     */
    long timeout() default 30;

    /**
     * 等待锁的时间（秒），默认10秒
     */
    long waitTime() default 10;

    /**
     * 获取锁失败时的提示信息
     */
    String message() default "获取锁失败，请稍后重试";

    /**
     * 是否自动释放锁，默认true
     */
    boolean autoRelease() default true;
}