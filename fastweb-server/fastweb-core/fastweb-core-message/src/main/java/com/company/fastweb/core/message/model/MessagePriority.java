package com.company.fastweb.core.message.model;

/**
 * 消息优先级枚举
 *
 * @author FastWeb
 */
public enum MessagePriority {

    /**
     * 低优先级
     */
    LOW(1, "低优先级"),

    /**
     * 普通优先级
     */
    NORMAL(2, "普通优先级"),

    /**
     * 高优先级
     */
    HIGH(3, "高优先级"),

    /**
     * 紧急优先级
     */
    URGENT(4, "紧急优先级");

    private final int level;
    private final String description;

    MessagePriority(int level, String description) {
        this.level = level;
        this.description = description;
    }

    public int getLevel() {
        return level;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据级别获取优先级
     */
    public static MessagePriority fromLevel(int level) {
        for (MessagePriority priority : values()) {
            if (priority.level == level) {
                return priority;
            }
        }
        throw new IllegalArgumentException("Unknown message priority level: " + level);
    }
}