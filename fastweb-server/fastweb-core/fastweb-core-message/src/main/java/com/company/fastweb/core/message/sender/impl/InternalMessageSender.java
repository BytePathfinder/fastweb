package com.company.fastweb.core.message.sender.impl;

import com.company.fastweb.core.message.model.Message;
import com.company.fastweb.core.message.model.MessageType;
import com.company.fastweb.core.message.sender.MessageSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 站内消息发送器
 *
 * @author FastWeb
 */
@Component
public class InternalMessageSender implements MessageSender {

    @Override
    public MessageType getSupportedType() {
        return MessageType.INTERNAL;
    }

    @Override
    public boolean send(Message message) {
        try {
            // 这里应该将消息存储到数据库，供用户在系统内查看
            // 为了演示，这里只是简单的日志输出
            System.out.println("发送站内消息:");
            System.out.println("用户: " + message.getReceiver());
            System.out.println("主题: " + message.getSubject());
            System.out.println("内容: " + message.getContent());
            
            // 模拟发送成功
            return true;
        } catch (Exception e) {
            System.err.println("站内消息发送失败: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public String getName() {
        return "InternalSender";
    }
}