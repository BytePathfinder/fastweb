package com.company.fastweb.core.message.sender.impl;

import com.company.fastweb.core.message.model.Message;
import com.company.fastweb.core.message.model.MessageType;
import com.company.fastweb.core.message.sender.MessageSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 短信消息发送器
 *
 * @author FastWeb
 */
@Component
@ConditionalOnProperty(prefix = "fastweb.message.sms", name = "enabled", havingValue = "true")
public class SmsMessageSender implements MessageSender {

    @Override
    public MessageType getSupportedType() {
        return MessageType.SMS;
    }

    @Override
    public boolean send(Message message) {
        try {
            // 这里应该集成实际的短信发送服务，如阿里云短信、腾讯云短信等
            // 为了演示，这里只是简单的日志输出
            System.out.println("发送短信消息:");
            System.out.println("手机号: " + message.getReceiver());
            System.out.println("内容: " + message.getContent());
            
            // 模拟发送成功
            return true;
        } catch (Exception e) {
            System.err.println("短信发送失败: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean isAvailable() {
        // 检查短信服务配置是否可用
        return true;
    }

    @Override
    public String getName() {
        return "SmsSender";
    }
}