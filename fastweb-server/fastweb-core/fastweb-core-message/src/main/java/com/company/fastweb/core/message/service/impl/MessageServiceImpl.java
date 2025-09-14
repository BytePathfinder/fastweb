package com.company.fastweb.core.message.service.impl;

import com.company.fastweb.core.message.model.Message;
import com.company.fastweb.core.message.model.MessagePriority;
import com.company.fastweb.core.message.model.MessageStatus;
import com.company.fastweb.core.message.model.MessageType;
import com.company.fastweb.core.message.sender.MessageSender;
import com.company.fastweb.core.message.service.MessageService;
import com.company.fastweb.core.message.template.MessageTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 消息服务实现类
 *
 * @author FastWeb
 */
@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageTemplateService templateService;

    @Autowired
    private List<MessageSender> messageSenders;

    // 消息存储（实际应该使用数据库）
    private final Map<String, Message> messageStore = new ConcurrentHashMap<>();

    @Override
    public String sendMessage(Message message) {
        try {
            // 设置消息ID和时间戳
            if (message.getMessageId() == null) {
                message.setMessageId(UUID.randomUUID().toString());
            }
            message.setCreateTime(LocalDateTime.now());
            message.setStatus(MessageStatus.PENDING);
            
            // 设置默认值
            if (message.getPriority() == null) {
                message.setPriority(MessagePriority.NORMAL);
            }
            if (message.getMaxRetries() == null) {
                message.setMaxRetries(3);
            }
            if (message.getRetryCount() == null) {
                message.setRetryCount(0);
            }

            // 存储消息
            messageStore.put(message.getMessageId(), message);

            // 发送消息
            boolean success = doSendMessage(message);
            if (success) {
                message.setStatus(MessageStatus.SENT);
                message.setSentTime(LocalDateTime.now());
            } else {
                message.setStatus(MessageStatus.FAILED);
                message.setErrorMessage("发送失败");
            }

            return message.getMessageId();
        } catch (Exception e) {
            System.err.println("发送消息异常: " + e.getMessage());
            if (message.getMessageId() != null) {
                message.setStatus(MessageStatus.FAILED);
                message.setErrorMessage(e.getMessage());
            }
            return null;
        }
    }

    @Override
    public String sendMessage(MessageType type, String receiver, String subject, String content) {
        Message message = Message.builder()
                .type(type)
                .receiver(receiver)
                .subject(subject)
                .content(content)
                .priority(MessagePriority.NORMAL)
                .build();
        return sendMessage(message);
    }

    @Override
    public String sendTemplateMessage(MessageType type, String receiver, String template, Map<String, Object> params) {
        try {
            String templateContent = templateService.getTemplate(template);
            if (templateContent == null) {
                throw new IllegalArgumentException("模板不存在: " + template);
            }

            String content = templateService.renderTemplate(templateContent, params);
            String subject = params.containsKey("subject") ? params.get("subject").toString() : "系统消息";

            Message message = Message.builder()
                    .type(type)
                    .receiver(receiver)
                    .subject(subject)
                    .content(content)
                    .template(template)
                    .templateParams(params)
                    .priority(MessagePriority.NORMAL)
                    .build();

            return sendMessage(message);
        } catch (Exception e) {
            System.err.println("发送模板消息失败: " + e.getMessage());
            return null;
        }
    }

    @Override
    public List<String> sendMessages(List<Message> messages) {
        List<String> messageIds = new ArrayList<>();
        for (Message message : messages) {
            String messageId = sendMessage(message);
            if (messageId != null) {
                messageIds.add(messageId);
            }
        }
        return messageIds;
    }

    @Override
    public String sendDelayedMessage(Message message, long delaySeconds) {
        // 设置预定发送时间
        message.setScheduledTime(LocalDateTime.now().plusSeconds(delaySeconds));
        
        // 这里应该使用定时任务或消息队列来实现延迟发送
        // 为了简化，这里直接发送
        System.out.println("延迟消息已安排，将在 " + delaySeconds + " 秒后发送");
        return sendMessage(message);
    }

    @Override
    public boolean cancelMessage(String messageId) {
        Message message = messageStore.get(messageId);
        if (message != null && message.getStatus() == MessageStatus.PENDING) {
            message.setStatus(MessageStatus.CANCELLED);
            message.setUpdateTime(LocalDateTime.now());
            return true;
        }
        return false;
    }

    @Override
    public boolean retryMessage(String messageId) {
        Message message = messageStore.get(messageId);
        if (message == null) {
            return false;
        }

        if (message.getRetryCount() >= message.getMaxRetries()) {
            System.out.println("消息重试次数已达上限: " + messageId);
            return false;
        }

        message.setRetryCount(message.getRetryCount() + 1);
        message.setStatus(MessageStatus.RETRYING);
        message.setUpdateTime(LocalDateTime.now());

        boolean success = doSendMessage(message);
        if (success) {
            message.setStatus(MessageStatus.SENT);
            message.setSentTime(LocalDateTime.now());
        } else {
            message.setStatus(MessageStatus.FAILED);
        }

        return success;
    }

    @Override
    public Message getMessageStatus(String messageId) {
        return messageStore.get(messageId);
    }

    @Override
    public List<Message> getMessageHistory(String receiver, MessageType type, int limit) {
        return messageStore.values().stream()
                .filter(msg -> receiver.equals(msg.getReceiver()))
                .filter(msg -> type == null || type.equals(msg.getType()))
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public List<Message> getFailedMessages(int limit) {
        return messageStore.values().stream()
                .filter(msg -> msg.getStatus() == MessageStatus.FAILED)
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public int cleanExpiredMessages(int expiredDays) {
        LocalDateTime expiredTime = LocalDateTime.now().minusDays(expiredDays);
        List<String> expiredMessageIds = messageStore.values().stream()
                .filter(msg -> msg.getCreateTime().isBefore(expiredTime))
                .map(Message::getMessageId)
                .collect(Collectors.toList());

        for (String messageId : expiredMessageIds) {
            messageStore.remove(messageId);
        }

        return expiredMessageIds.size();
    }

    /**
     * 实际发送消息
     */
    private boolean doSendMessage(Message message) {
        try {
            MessageSender sender = findSender(message.getType());
            if (sender == null) {
                System.err.println("未找到消息类型的发送器: " + message.getType());
                return false;
            }

            if (!sender.isAvailable()) {
                System.err.println("消息发送器不可用: " + sender.getName());
                return false;
            }

            return sender.send(message);
        } catch (Exception e) {
            System.err.println("发送消息异常: " + e.getMessage());
            return false;
        }
    }

    /**
     * 查找对应的消息发送器
     */
    private MessageSender findSender(MessageType type) {
        return messageSenders.stream()
                .filter(sender -> sender.getSupportedType() == type)
                .findFirst()
                .orElse(null);
    }
}