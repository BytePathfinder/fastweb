package com.company.fastweb.core.security.annotation;

import java.lang.annotation.*;

/**
 * 功能权限注解
 * 检查用户是否拥有指定的功能权限
 *
 * @author FastWeb
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermissions {

    /**
     * 需要的权限列表
     */
    String[] value();

    /**
     * 逻辑关系：AND - 必须拥有所有权限，OR - 拥有任一权限即可
     */
    Logical logical() default Logical.AND;

    /**
     * 权限检查失败时的错误消息
     */
    String message() default "功能权限不足";

    /**
     * 错误码
     */
    String code() default "FUNCTION_PERMISSION_DENIED";

    /**
     * 逻辑关系枚举
     */
    enum Logical {
        AND, OR
    }
}