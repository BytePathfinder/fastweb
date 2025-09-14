package com.company.fastweb.core.message.sender.impl;

import com.company.fastweb.core.message.model.Message;
import com.company.fastweb.core.message.model.MessageType;
import com.company.fastweb.core.message.sender.MessageSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 邮件消息发送器
 *
 * @author FastWeb
 */
@Component
@ConditionalOnProperty(prefix = "fastweb.message.email", name = "enabled", havingValue = "true")
public class EmailMessageSender implements MessageSender {

    @Override
    public MessageType getSupportedType() {
        return MessageType.EMAIL;
    }

    @Override
    public boolean send(Message message) {
        try {
            // 这里应该集成实际的邮件发送服务，如Spring Mail或第三方邮件服务
            // 为了演示，这里只是简单的日志输出
            System.out.println("发送邮件消息:");
            System.out.println("收件人: " + message.getReceiver());
            System.out.println("主题: " + message.getSubject());
            System.out.println("内容: " + message.getContent());
            
            // 模拟发送成功
            return true;
        } catch (Exception e) {
            System.err.println("邮件发送失败: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean isAvailable() {
        // 检查邮件服务配置是否可用
        return true;
    }

    @Override
    public String getName() {
        return "EmailSender";
    }
}