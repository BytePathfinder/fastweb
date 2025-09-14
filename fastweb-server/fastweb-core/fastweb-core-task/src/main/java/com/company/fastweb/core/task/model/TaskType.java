package com.company.fastweb.core.task.model;

/**
 * 任务类型枚举
 *
 * @author FastWeb
 */
public enum TaskType {

    /**
     * 简单任务
     */
    SIMPLE("simple", "简单任务"),

    /**
     * Cron表达式任务
     */
    CRON("cron", "Cron表达式任务"),

    /**
     * 固定延迟任务
     */
    FIXED_DELAY("fixed_delay", "固定延迟任务"),

    /**
     * 固定频率任务
     */
    FIXED_RATE("fixed_rate", "固定频率任务"),

    /**
     * 一次性任务
     */
    ONCE("once", "一次性任务");

    private final String code;
    private final String description;

    TaskType(String code, String description) {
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
     * 根据代码获取任务类型
     */
    public static TaskType fromCode(String code) {
        for (TaskType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown task type code: " + code);
    }
}