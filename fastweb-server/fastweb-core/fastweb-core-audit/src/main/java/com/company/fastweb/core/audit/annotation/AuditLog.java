package com.company.fastweb.core.audit.annotation;

import com.company.fastweb.core.audit.model.OperationType;

import java.lang.annotation.*;

/**
 * 审计日志注解
 *
 * @author FastWeb
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuditLog {

    /**
     * 操作类型
     */
    OperationType value() default OperationType.OTHER;

    /**
     * 操作模块
     */
    String module() default "";

    /**
     * 操作功能
     */
    String function() default "";

    /**
     * 操作描述
     */
    String description() default "";

    /**
     * 是否记录请求参数
     */
    boolean includeParams() default true;

    /**
     * 是否记录响应数据
     */
    boolean includeResponse() default false;

    /**
     * 是否记录异常信息
     */
    boolean includeException() default true;

    /**
     * 敏感参数名称（不记录的参数）
     */
    String[] excludeParams() default {"password", "oldPassword", "newPassword", "confirmPassword", "token", "secret"};

    /**
     * 是否异步记录
     */
    boolean async() default true;

    /**
     * 业务数据SpEL表达式
     */
    String businessData() default "";
}