package com.company.fastweb.core.exception;

import lombok.Getter;

/**
 * 参数校验异常
 *
 * @author FastWeb
 */
@Getter
public class ValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    private final String code;

    /**
     * 错误消息
     */
    private final String message;

    public ValidationException(String message) {
        super(message);
        this.code = "VALIDATION_ERROR";
        this.message = message;
    }

    public ValidationException(String code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
        this.code = "VALIDATION_ERROR";
        this.message = message;
    }

    public ValidationException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }

    /**
     * 创建参数校验异常
     */
    public static ValidationException of(String message) {
        return new ValidationException(message);
    }

    /**
     * 创建参数校验异常
     */
    public static ValidationException of(String code, String message) {
        return new ValidationException(code, message);
    }

    /**
     * 创建参数校验异常
     */
    public static ValidationException of(String message, Throwable cause) {
        return new ValidationException(message, cause);
    }

    /**
     * 创建参数校验异常
     */
    public static ValidationException of(String code, String message, Throwable cause) {
        return new ValidationException(code, message, cause);
    }
}