package com.company.fastweb.core.exception;

import lombok.Getter;

/**
 * 认证异常
 *
 * @author FastWeb
 */
@Getter
public class AuthException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    private final String code;

    /**
     * 错误消息
     */
    private final String message;

    public AuthException(String message) {
        super(message);
        this.code = "AUTH_ERROR";
        this.message = message;
    }

    public AuthException(String code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public AuthException(String message, Throwable cause) {
        super(message, cause);
        this.code = "AUTH_ERROR";
        this.message = message;
    }

    public AuthException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }

    /**
     * 创建认证异常
     */
    public static AuthException of(String message) {
        return new AuthException(message);
    }

    /**
     * 创建认证异常
     */
    public static AuthException of(String code, String message) {
        return new AuthException(code, message);
    }

    /**
     * 创建认证异常
     */
    public static AuthException of(String message, Throwable cause) {
        return new AuthException(message, cause);
    }

    /**
     * 创建认证异常
     */
    public static AuthException of(String code, String message, Throwable cause) {
        return new AuthException(code, message, cause);
    }
}