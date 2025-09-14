package com.company.fastweb.core.audit.model;

/**
 * 操作结果枚举
 *
 * @author FastWeb
 */
public enum OperationResult {

    /**
     * 成功
     */
    SUCCESS("SUCCESS", "成功"),

    /**
     * 失败
     */
    FAILURE("FAILURE", "失败"),

    /**
     * 异常
     */
    ERROR("ERROR", "异常"),

    /**
     * 部分成功
     */
    PARTIAL_SUCCESS("PARTIAL_SUCCESS", "部分成功"),

    /**
     * 未知
     */
    UNKNOWN("UNKNOWN", "未知");

    private final String code;
    private final String description;

    OperationResult(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据代码获取操作结果
     */
    public static OperationResult fromCode(String code) {
        for (OperationResult result : values()) {
            if (result.code.equals(code)) {
                return result;
            }
        }
        return UNKNOWN;
    }
}