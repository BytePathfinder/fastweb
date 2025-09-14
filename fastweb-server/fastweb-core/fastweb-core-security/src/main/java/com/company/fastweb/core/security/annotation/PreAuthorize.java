package com.company.fastweb.core.security.annotation;

import java.lang.annotation.*;

/**
 * 预授权注解
 * 基于SpEL表达式的权限控制
 *
 * @author FastWeb
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PreAuthorize {

    /**
     * Spring EL表达式
     * 支持的表达式：
     * - hasRole('admin'): 是否拥有角色
     * - hasAnyRole('admin', 'user'): 是否拥有任一角色
     * - hasPermission('user:create'): 是否拥有权限
     * - hasAnyPermission('user:create', 'user:update'): 是否拥有任一权限
     * - isAuthenticated(): 是否已认证
     * - isAnonymous(): 是否匿名用户
     */
    String value();

    /**
     * 权限检查失败时的错误消息
     */
    String message() default "权限不足";

    /**
     * 错误码
     */
    String code() default "PERMISSION_DENIED";
}