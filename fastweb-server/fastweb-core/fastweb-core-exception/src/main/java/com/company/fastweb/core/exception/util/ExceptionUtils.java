package com.company.fastweb.core.exception.util;

import com.company.fastweb.core.exception.BizException;
import com.company.fastweb.core.exception.SystemException;
import com.company.fastweb.core.exception.ValidationException;
import com.company.fastweb.core.exception.AuthException;

/**
 * 异常工具类
 *
 * @author FastWeb
 */
public class ExceptionUtils {

    /**
     * 抛出业务异常
     */
    public static void throwBiz(String message) {
        throw BizException.of(message);
    }

    /**
     * 抛出业务异常
     */
    public static void throwBiz(String code, String message) {
        throw BizException.of(code, message);
    }

    /**
     * 抛出系统异常
     */
    public static void throwSystem(String message) {
        throw SystemException.of(message);
    }

    /**
     * 抛出系统异常
     */
    public static void throwSystem(String code, String message) {
        throw SystemException.of(code, message);
    }

    /**
     * 抛出参数校验异常
     */
    public static void throwValidation(String message) {
        throw ValidationException.of(message);
    }

    /**
     * 抛出参数校验异常
     */
    public static void throwValidation(String code, String message) {
        throw ValidationException.of(code, message);
    }

    /**
     * 抛出认证异常
     */
    public static void throwAuth(String message) {
        throw AuthException.of(message);
    }

    /**
     * 抛出认证异常
     */
    public static void throwAuth(String code, String message) {
        throw AuthException.of(code, message);
    }

    /**
     * 条件业务异常 - 条件为true时抛出异常
     */
    public static void throwBizIf(boolean condition, String message) {
        if (condition) {
            throwBiz(message);
        }
    }

    /**
     * 条件业务异常 - 条件为true时抛出异常
     */
    public static void throwBizIf(boolean condition, String code, String message) {
        if (condition) {
            throwBiz(code, message);
        }
    }

    /**
     * 条件系统异常 - 条件为true时抛出异常
     */
    public static void throwSystemIf(boolean condition, String message) {
        if (condition) {
            throwSystem(message);
        }
    }

    /**
     * 条件系统异常 - 条件为true时抛出异常
     */
    public static void throwSystemIf(boolean condition, String code, String message) {
        if (condition) {
            throwSystem(code, message);
        }
    }

    /**
     * 空值检查 - 为null时抛出业务异常
     */
    public static <T> T checkNotNull(T obj, String message) {
        throwBizIf(obj == null, message);
        return obj;
    }

    /**
     * 空值检查 - 为null时抛出业务异常
     */
    public static <T> T checkNotNull(T obj, String code, String message) {
        throwBizIf(obj == null, code, message);
        return obj;
    }

    /**
     * 字符串空值检查 - 为空时抛出业务异常
     */
    public static String checkNotBlank(String str, String message) {
        throwBizIf(str == null || str.trim().isEmpty(), message);
        return str;
    }

    /**
     * 字符串空值检查 - 为空时抛出业务异常
     */
    public static String checkNotBlank(String str, String code, String message) {
        throwBizIf(str == null || str.trim().isEmpty(), code, message);
        return str;
    }

    /**
     * 参数检查 - 条件为false时抛出参数校验异常
     */
    public static void checkArgument(boolean condition, String message) {
        if (!condition) {
            throwValidation(message);
        }
    }

    /**
     * 参数检查 - 条件为false时抛出参数校验异常
     */
    public static void checkArgument(boolean condition, String code, String message) {
        if (!condition) {
            throwValidation(code, message);
        }
    }

    /**
     * 状态检查 - 条件为false时抛出业务异常
     */
    public static void checkState(boolean condition, String message) {
        throwBizIf(!condition, message);
    }

    /**
     * 状态检查 - 条件为false时抛出业务异常
     */
    public static void checkState(boolean condition, String code, String message) {
        throwBizIf(!condition, code, message);
    }
}