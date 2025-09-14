package com.company.fastweb.core.message.util;

import com.company.fastweb.core.message.model.Message;
import com.company.fastweb.core.message.model.MessagePriority;
import com.company.fastweb.core.message.model.MessageType;
import com.company.fastweb.core.message.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 消息工具类
 *
 * @author FastWeb
 */
@Component
public class MessageUtils {

    private static MessageService messageService;

    @Autowired
    public void setMessageService(MessageService messageService) {
        MessageUtils.messageService = messageService;
    }

    /**
     * 发送邮件
     */
    public static String sendEmail(String to, String subject, String content) {
        return messageService.sendMessage(MessageType.EMAIL, to, subject, content);
    }

    /**
     * 发送短信
     */
    public static String sendSms(String phone, String content) {
        return messageService.sendMessage(MessageType.SMS, phone, "短信通知", content);
    }

    /**
     * 发送站内消息
     */
    public static String sendInternal(String userId, String subject, String content) {
        return messageService.sendMessage(MessageType.INTERNAL, userId, subject, content);
    }

    /**
     * 发送推送消息
     */
    public static String sendPush(String userId, String title, String content) {
        return messageService.sendMessage(MessageType.PUSH, userId, title, content);
    }

    /**
     * 发送验证码邮件
     */
    public static String sendVerifyEmail(String email, String code, int expireMinutes) {
        Map<String, Object> params = new HashMap<>();
        params.put("verifyCode", code);
        params.put("expireMinutes", expireMinutes);
        params.put("subject", "邮箱验证码");
        
        return messageService.sendTemplateMessage(MessageType.EMAIL, email, "email.verify", params);
    }

    /**
     * 发送验证码短信
     */
    public static String sendVerifySms(String phone, String code, int expireMinutes) {
        Map<String, Object> params = new HashMap<>();
        params.put("verifyCode", code);
        params.put("expireMinutes", expireMinutes);
        
        return messageService.sendTemplateMessage(MessageType.SMS, phone, "sms.verify", params);
    }

    /**
     * 发送欢迎消息
     */
    public static String sendWelcomeMessage(String userId, String userName, String appName) {
        Map<String, Object> params = new HashMap<>();
        params.put("userName", userName);
        params.put("appName", appName);
        params.put("subject", "欢迎加入" + appName);
        
        return messageService.sendTemplateMessage(MessageType.INTERNAL, userId, "user.welcome", params);
    }

    /**
     * 发送密码重置消息
     */
    public static String sendPasswordReset(String contact, String userName, String code, int expireMinutes) {
        Map<String, Object> params = new HashMap<>();
        params.put("userName", userName);
        params.put("verifyCode", code);
        params.put("expireMinutes", expireMinutes);
        params.put("subject", "密码重置验证码");
        
        // 根据联系方式判断发送类型
        MessageType type = contact.contains("@") ? MessageType.EMAIL : MessageType.SMS;
        return messageService.sendTemplateMessage(type, contact, "user.password.reset", params);
    }

    /**
     * 发送订单确认消息
     */
    public static String sendOrderConfirm(String userId, String userName, String orderNo, 
                                         String amount, int deliveryDays) {
        Map<String, Object> params = new HashMap<>();
        params.put("userName", userName);
        params.put("orderNo", orderNo);
        params.put("amount", amount);
        params.put("deliveryDays", deliveryDays);
        params.put("subject", "订单确认通知");
        
        return messageService.sendTemplateMessage(MessageType.INTERNAL, userId, "order.confirm", params);
    }

    /**
     * 发送系统通知
     */
    public static String sendSystemNotification(String userId, String title, String content) {
        Map<String, Object> params = new HashMap<>();
        params.put("title", title);
        params.put("content", content);
        params.put("notifyTime", java.time.LocalDateTime.now().toString());
        params.put("subject", title);
        
        return messageService.sendTemplateMessage(MessageType.INTERNAL, userId, "system.notification", params);
    }

    /**
     * 创建高优先级消息
     */
    public static Message createUrgentMessage(MessageType type, String receiver, String subject, String content) {
        return Message.builder()
                .type(type)
                .receiver(receiver)
                .subject(subject)
                .content(content)
                .priority(MessagePriority.URGENT)
                .maxRetries(5)
                .build();
    }

    /**
     * 创建低优先级消息
     */
    public static Message createLowPriorityMessage(MessageType type, String receiver, String subject, String content) {
        return Message.builder()
                .type(type)
                .receiver(receiver)
                .subject(subject)
                .content(content)
                .priority(MessagePriority.LOW)
                .maxRetries(1)
                .build();
    }
}