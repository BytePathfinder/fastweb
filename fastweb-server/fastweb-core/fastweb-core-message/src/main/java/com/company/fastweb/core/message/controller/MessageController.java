package com.company.fastweb.core.message.controller;

import com.company.fastweb.core.message.model.Message;
import com.company.fastweb.core.message.model.MessageType;
import com.company.fastweb.core.message.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 消息管理控制器
 *
 * @author FastWeb
 */
@RestController
@RequestMapping("/api/admin/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    /**
     * 发送消息
     */
    @PostMapping("/send")
    public ResponseEntity<String> sendMessage(@RequestBody Message message) {
        String messageId = messageService.sendMessage(message);
        return ResponseEntity.ok(messageId);
    }

    /**
     * 发送简单消息
     */
    @PostMapping("/send/simple")
    public ResponseEntity<String> sendSimpleMessage(
            @RequestParam MessageType type,
            @RequestParam String receiver,
            @RequestParam String subject,
            @RequestParam String content) {
        String messageId = messageService.sendMessage(type, receiver, subject, content);
        return ResponseEntity.ok(messageId);
    }

    /**
     * 发送模板消息
     */
    @PostMapping("/send/template")
    public ResponseEntity<String> sendTemplateMessage(
            @RequestParam MessageType type,
            @RequestParam String receiver,
            @RequestParam String template,
            @RequestBody Map<String, Object> params) {
        String messageId = messageService.sendTemplateMessage(type, receiver, template, params);
        return ResponseEntity.ok(messageId);
    }

    /**
     * 批量发送消息
     */
    @PostMapping("/send/batch")
    public ResponseEntity<List<String>> sendMessages(@RequestBody List<Message> messages) {
        List<String> messageIds = messageService.sendMessages(messages);
        return ResponseEntity.ok(messageIds);
    }

    /**
     * 发送延迟消息
     */
    @PostMapping("/send/delayed")
    public ResponseEntity<String> sendDelayedMessage(
            @RequestBody Message message,
            @RequestParam long delaySeconds) {
        String messageId = messageService.sendDelayedMessage(message, delaySeconds);
        return ResponseEntity.ok(messageId);
    }

    /**
     * 取消消息
     */
    @PostMapping("/{messageId}/cancel")
    public ResponseEntity<Boolean> cancelMessage(@PathVariable String messageId) {
        boolean success = messageService.cancelMessage(messageId);
        return ResponseEntity.ok(success);
    }

    /**
     * 重试消息
     */
    @PostMapping("/{messageId}/retry")
    public ResponseEntity<Boolean> retryMessage(@PathVariable String messageId) {
        boolean success = messageService.retryMessage(messageId);
        return ResponseEntity.ok(success);
    }

    /**
     * 查询消息状态
     */
    @GetMapping("/{messageId}")
    public ResponseEntity<Message> getMessageStatus(@PathVariable String messageId) {
        Message message = messageService.getMessageStatus(messageId);
        return message != null ? ResponseEntity.ok(message) : ResponseEntity.notFound().build();
    }

    /**
     * 查询消息历史
     */
    @GetMapping("/history")
    public ResponseEntity<List<Message>> getMessageHistory(
            @RequestParam String receiver,
            @RequestParam(required = false) MessageType type,
            @RequestParam(defaultValue = "20") int limit) {
        List<Message> messages = messageService.getMessageHistory(receiver, type, limit);
        return ResponseEntity.ok(messages);
    }

    /**
     * 获取失败的消息
     */
    @GetMapping("/failed")
    public ResponseEntity<List<Message>> getFailedMessages(
            @RequestParam(defaultValue = "50") int limit) {
        List<Message> messages = messageService.getFailedMessages(limit);
        return ResponseEntity.ok(messages);
    }

    /**
     * 清理过期消息
     */
    @DeleteMapping("/cleanup")
    public ResponseEntity<Integer> cleanExpiredMessages(
            @RequestParam(defaultValue = "30") int expiredDays) {
        int cleanedCount = messageService.cleanExpiredMessages(expiredDays);
        return ResponseEntity.ok(cleanedCount);
    }
}