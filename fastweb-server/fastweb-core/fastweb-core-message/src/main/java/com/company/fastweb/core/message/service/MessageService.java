package com.company.fastweb.core.message.service;

import com.company.fastweb.core.message.model.Message;
import com.company.fastweb.core.message.model.MessageType;

import java.util.List;
import java.util.Map;

/**
 * 消息服务接口
 *
 * @author FastWeb
 */
public interface MessageService {

    /**
     * 发送消息
     *
     * @param message 消息对象
     * @return 消息ID
     */
    String sendMessage(Message message);

    /**
     * 发送简单消息
     *
     * @param type 消息类型
     * @param receiver 接收者
     * @param subject 主题
     * @param content 内容
     * @return 消息ID
     */
    String sendMessage(MessageType type, String receiver, String subject, String content);

    /**
     * 发送模板消息
     *
     * @param type 消息类型
     * @param receiver 接收者
     * @param template 模板
     * @param params 模板参数
     * @return 消息ID
     */
    String sendTemplateMessage(MessageType type, String receiver, String template, Map<String, Object> params);

    /**
     * 批量发送消息
     *
     * @param messages 消息列表
     * @return 消息ID列表
     */
    List<String> sendMessages(List<Message> messages);

    /**
     * 发送定时消息
     *
     * @param message 消息对象
     * @param delaySeconds 延迟秒数
     * @return 消息ID
     */
    String sendDelayedMessage(Message message, long delaySeconds);

    /**
     * 取消消息
     *
     * @param messageId 消息ID
     * @return 是否成功
     */
    boolean cancelMessage(String messageId);

    /**
     * 重试失败的消息
     *
     * @param messageId 消息ID
     * @return 是否成功
     */
    boolean retryMessage(String messageId);

    /**
     * 查询消息状态
     *
     * @param messageId 消息ID
     * @return 消息对象
     */
    Message getMessageStatus(String messageId);

    /**
     * 查询消息历史
     *
     * @param receiver 接收者
     * @param type 消息类型
     * @param limit 限制数量
     * @return 消息列表
     */
    List<Message> getMessageHistory(String receiver, MessageType type, int limit);

    /**
     * 获取失败的消息
     *
     * @param limit 限制数量
     * @return 消息列表
     */
    List<Message> getFailedMessages(int limit);

    /**
     * 清理过期消息
     *
     * @param expiredDays 过期天数
     * @return 清理数量
     */
    int cleanExpiredMessages(int expiredDays);
}