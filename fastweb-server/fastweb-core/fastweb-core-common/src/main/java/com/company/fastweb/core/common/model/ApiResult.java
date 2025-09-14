package com.company.fastweb.core.common.model;

import com.company.fastweb.core.common.constant.CommonConstants;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一API响应结果封装
 *
 * @author FastWeb
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 响应状态码
     */
    private String code;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 请求追踪ID
     */
    private String traceId;

    /**
     * 成功响应
     */
    public static <T> ApiResult<T> success() {
        return success(null);
    }

    /**
     * 成功响应
     */
    public static <T> ApiResult<T> success(T data) {
        return success(CommonConstants.SUCCESS_MSG, data);
    }

    /**
     * 成功响应
     */
    public static <T> ApiResult<T> success(String message, T data) {
        ApiResult<T> result = new ApiResult<>();
        result.code = CommonConstants.SUCCESS;
        result.message = message;
        result.data = data;
        result.timestamp = System.currentTimeMillis();
        return result;
    }

    /**
     * 失败响应
     */
    public static <T> ApiResult<T> fail() {
        return fail(CommonConstants.FAIL_MSG);
    }

    /**
     * 失败响应
     */
    public static <T> ApiResult<T> fail(String message) {
        return fail(CommonConstants.FAIL, message);
    }

    /**
     * 失败响应
     */
    public static <T> ApiResult<T> fail(String code, String message) {
        ApiResult<T> result = new ApiResult<>();
        result.code = code;
        result.message = message;
        result.timestamp = System.currentTimeMillis();
        return result;
    }

    /**
     * 自定义响应
     */
    public static <T> ApiResult<T> result(String code, String message, T data) {
        ApiResult<T> result = new ApiResult<>();
        result.code = code;
        result.message = message;
        result.data = data;
        result.timestamp = System.currentTimeMillis();
        return result;
    }

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return CommonConstants.SUCCESS.equals(this.code);
    }

    /**
     * 设置追踪ID
     */
    public ApiResult<T> trace(String traceId) {
        this.traceId = traceId;
        return this;
    }
}