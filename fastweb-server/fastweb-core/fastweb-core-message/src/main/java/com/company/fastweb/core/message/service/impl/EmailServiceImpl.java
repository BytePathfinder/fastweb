package com.company.fastweb.core.message.service.impl;

import com.company.fastweb.core.message.model.dto.EmailDTO;
import com.company.fastweb.core.message.model.vo.EmailSendResultVO;
import com.company.fastweb.core.message.config.MessageProperties;
import com.company.fastweb.core.message.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.File;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

/**
 * 邮件服务实现类
 *
 * @author FastWeb
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final MessageProperties properties;

    // 邮箱格式验证正则
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );

    // 统计信息
    private final AtomicLong totalSent = new AtomicLong(0);
    private final AtomicLong totalSuccess = new AtomicLong(0);
    private final AtomicLong totalFailed = new AtomicLong(0);

    @Override
    public EmailSendResultVO sendSimpleEmail(String to, String subject, String content) {
        return sendSimpleEmail(Collections.singletonList(to), subject, content);
    }

    @Override
    public EmailSendResultVO sendSimpleEmail(List<String> toList, String subject, String content) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(getFromAddress());
            message.setTo(toList.toArray(new String[0]));
            message.setSubject(subject);
            message.setText(content);
            message.setSentDate(new Date());

            mailSender.send(message);
            
            totalSent.incrementAndGet();
            totalSuccess.incrementAndGet();
            
            return createSuccessResult(toList, subject, "邮件发送成功");
        } catch (Exception e) {
            log.error("发送简单邮件失败: to={}, subject={}", toList, subject, e);
            totalSent.incrementAndGet();
            totalFailed.incrementAndGet();
            
            return createFailureResult(toList, subject, "邮件发送失败: " + e.getMessage());
        }
    }

    @Override
    public EmailSendResultVO sendHtmlEmail(String to, String subject, String content) {
        return sendHtmlEmail(Collections.singletonList(to), subject, content);
    }

    @Override
    public EmailSendResultVO sendHtmlEmail(List<String> toList, String subject, String content) {
        // 简化实现，直接使用简单邮件
        return sendSimpleEmail(toList, subject, content);
    }

    @Override
    public EmailSendResultVO sendEmailWithAttachments(String to, String subject, String content, List<File> attachments) {
        // 简化实现
        return sendSimpleEmail(to, subject, content);
    }

    @Override
    public EmailSendResultVO sendTemplateEmail(String to, String subject, String templateName, Map<String, Object> variables) {
        return sendTemplateEmail(Collections.singletonList(to), subject, templateName, variables);
    }

    @Override
    public EmailSendResultVO sendTemplateEmail(List<String> toList, String subject, String templateName, Map<String, Object> variables) {
        String content = processTemplate(templateName, variables);
        return sendSimpleEmail(toList, subject, content);
    }

    @Override
    public EmailSendResultVO sendEmail(EmailDTO emailDTO) {
        return sendSimpleEmail(emailDTO.getTo(), emailDTO.getSubject(), emailDTO.getContent());
    }

    @Async
    @Override
    public CompletableFuture<EmailSendResultVO> sendSimpleEmailAsync(String to, String subject, String content) {
        return CompletableFuture.completedFuture(sendSimpleEmail(to, subject, content));
    }

    @Async
    @Override
    public CompletableFuture<EmailSendResultVO> sendHtmlEmailAsync(String to, String subject, String content) {
        return CompletableFuture.completedFuture(sendHtmlEmail(to, subject, content));
    }

    @Async
    @Override
    public CompletableFuture<EmailSendResultVO> sendTemplateEmailAsync(String to, String subject, String templateName, Map<String, Object> variables) {
        return CompletableFuture.completedFuture(sendTemplateEmail(to, subject, templateName, variables));
    }

    @Async
    @Override
    public CompletableFuture<EmailSendResultVO> sendEmailAsync(EmailDTO emailDTO) {
        return CompletableFuture.completedFuture(sendEmail(emailDTO));
    }

    @Override
    public List<EmailSendResultVO> batchSendEmail(List<EmailDTO> emailList) {
        List<EmailSendResultVO> results = new ArrayList<>();
        for (EmailDTO emailDTO : emailList) {
            results.add(sendEmail(emailDTO));
        }
        return results;
    }

    @Async
    @Override
    public CompletableFuture<List<EmailSendResultVO>> batchSendEmailAsync(List<EmailDTO> emailList) {
        return CompletableFuture.completedFuture(batchSendEmail(emailList));
    }

    @Override
    public boolean validateEmail(String email) {
        return StringUtils.hasText(email) && EMAIL_PATTERN.matcher(email).matches();
    }

    @Override
    public Map<String, Object> getEmailStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalSent", totalSent.get());
        statistics.put("totalSuccess", totalSuccess.get());
        statistics.put("totalFailed", totalFailed.get());
        statistics.put("successRate", totalSent.get() > 0 ? (double) totalSuccess.get() / totalSent.get() : 0.0);
        statistics.put("lastUpdateTime", LocalDateTime.now());
        return statistics;
    }

    private String getFromAddress() {
        return "noreply@fastweb.com";
    }

    private String processTemplate(String templateName, Map<String, Object> variables) {
        String template = loadTemplate(templateName);
        if (variables != null) {
            for (Map.Entry<String, Object> entry : variables.entrySet()) {
                template = template.replace("${" + entry.getKey() + "}", String.valueOf(entry.getValue()));
            }
        }
        return template;
    }

    private String loadTemplate(String templateName) {
        return "邮件模板: " + templateName + ", 内容: ${content}";
    }
    
    private EmailSendResultVO createSuccessResult(List<String> toList, String subject, String message) {
        return EmailSendResultVO.builder()
                .success(true)
                .messageId(UUID.randomUUID().toString())
                .recipients(toList)
                .subject(subject)
                .sendTime(LocalDateTime.now())
                .message(message)
                .build();
    }
    
    private EmailSendResultVO createFailureResult(List<String> toList, String subject, String message) {
        return EmailSendResultVO.builder()
                .success(false)
                .recipients(toList)
                .subject(subject)
                .sendTime(LocalDateTime.now())
                .message(message)
                .errorCode("EMAIL_SEND_ERROR")
                .build();
    }
}