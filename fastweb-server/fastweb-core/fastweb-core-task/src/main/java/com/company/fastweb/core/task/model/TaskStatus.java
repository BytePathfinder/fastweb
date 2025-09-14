package com.company.fastweb.core.task.model;

/**
 * 任务状态枚举
 *
 * @author FastWeb
 */
public enum TaskStatus {

    /**
     * 启用
     */
    ENABLED("enabled", "启用"),

    /**
     * 禁用
     */
    DISABLED("disabled", "禁用"),

    /**
     * 运行中
     */
    RUNNING("running", "运行中"),

    /**
     * 暂停
     */
    PAUSED("paused", "暂停"),

    /**
     * 已完成
     */
    COMPLETED("completed", "已完成"),

    /**
     * 错误
     */
    ERROR("error", "错误");

    private final String code;
    private final String description;

    TaskStatus(String code, String description) {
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
     * 根据代码获取任务状态
     */
    public static TaskStatus fromCode(String code) {
        for (TaskStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown task status code: " + code);
    }
}