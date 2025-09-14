package com.company.fastweb.core.message.sender;

import com.company.fastweb.core.message.model.Message;
import com.company.fastweb.core.message.model.MessageType;

/**
 * 消息发送器接口
 *
 * @author FastWeb
 */
public interface MessageSender {

    /**
     * 支持的消息类型
     *
     * @return 消息类型
     */
    MessageType getSupportedType();

    /**
     * 发送消息
     *
     * @param message 消息对象
     * @return 是否发送成功
     */
    boolean send(Message message);

    /**
     * 检查发送器是否可用
     *
     * @return 是否可用
     */
    boolean isAvailable();

    /**
     * 获取发送器名称
     *
     * @return 发送器名称
     */
    String getName();
}