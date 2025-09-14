package com.company.fastweb.core.message.model;

/**
 * 消息类型枚举
 *
 * @author FastWeb
 */
public enum MessageType {

    /**
     * 邮件消息
     */
    EMAIL("email", "邮件消息"),

    /**
     * 短信消息
     */
    SMS("sms", "短信消息"),

    /**
     * 推送消息
     */
    PUSH("push", "推送消息"),

    /**
     * 站内消息
     */
    INTERNAL("internal", "站内消息"),

    /**
     * 微信消息
     */
    WECHAT("wechat", "微信消息"),

    /**
     * 钉钉消息
     */
    DINGTALK("dingtalk", "钉钉消息"),

    /**
     * Slack消息
     */
    SLACK("slack", "Slack消息"),

    /**
     * Webhook消息
     */
    WEBHOOK("webhook", "Webhook消息");

    private final String code;
    private final String description;

    MessageType(String code, String description) {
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
     * 根据代码获取消息类型
     */
    public static MessageType fromCode(String code) {
        for (MessageType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown message type code: " + code);
    }
}