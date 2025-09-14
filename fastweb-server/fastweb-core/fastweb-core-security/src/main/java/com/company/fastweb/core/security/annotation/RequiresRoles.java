package com.company.fastweb.core.security.annotation;

import java.lang.annotation.*;

/**
 * 角色权限注解
 * 检查用户是否拥有指定角色
 *
 * @author FastWeb
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresRoles {

    /**
     * 需要的角色列表
     */
    String[] value();

    /**
     * 逻辑关系：AND - 必须拥有所有角色，OR - 拥有任一角色即可
     */
    Logical logical() default Logical.AND;

    /**
     * 权限检查失败时的错误消息
     */
    String message() default "角色权限不足";

    /**
     * 错误码
     */
    String code() default "ROLE_PERMISSION_DENIED";

    /**
     * 逻辑关系枚举
     */
    enum Logical {
        AND, OR
    }
}