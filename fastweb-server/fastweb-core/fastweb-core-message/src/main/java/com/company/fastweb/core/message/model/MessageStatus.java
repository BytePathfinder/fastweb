package com.company.fastweb.core.message.model;

/**
 * 消息状态枚举
 *
 * @author FastWeb
 */
public enum MessageStatus {

    /**
     * 待发送
     */
    PENDING("pending", "待发送"),

    /**
     * 发送中
     */
    SENDING("sending", "发送中"),

    /**
     * 发送成功
     */
    SENT("sent", "发送成功"),

    /**
     * 发送失败
     */
    FAILED("failed", "发送失败"),

    /**
     * 已取消
     */
    CANCELLED("cancelled", "已取消"),

    /**
     * 已过期
     */
    EXPIRED("expired", "已过期"),

    /**
     * 重试中
     */
    RETRYING("retrying", "重试中");

    private final String code;
    private final String description;

    MessageStatus(String code, String description) {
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
     * 根据代码获取消息状态
     */
    public static MessageStatus fromCode(String code) {
        for (MessageStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown message status code: " + code);
    }
}