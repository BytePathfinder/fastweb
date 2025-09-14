package com.company.fastweb.core.message.config;

import com.company.fastweb.core.message.service.EmailService;
import com.company.fastweb.core.message.service.MessageService;
import com.company.fastweb.core.message.service.SmsService;
import com.company.fastweb.core.message.service.impl.EmailServiceImpl;
import com.company.fastweb.core.message.service.impl.MessageServiceImpl;
import com.company.fastweb.core.message.service.impl.SmsServiceImpl;
import com.company.fastweb.core.message.template.MessageTemplateService;
import com.company.fastweb.core.message.template.impl.SimpleMessageTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.mail.javamail.JavaMailSender;

/**
 * 消息服务自动配置
 *
 * @author FastWeb
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(MessageProperties.class)
@ConditionalOnProperty(prefix = "fastweb.message", name = "enabled", havingValue = "true", matchIfMissing = true)
@ComponentScan(basePackages = "com.company.fastweb.core.message")
public class MessageAutoConfiguration {

    /**
     * 消息模板服务
     */
    @Bean
    @ConditionalOnMissingBean
    public MessageTemplateService messageTemplateService() {
        log.info("初始化消息模板服务");
        return new SimpleMessageTemplateService();
    }

    /**
     * 消息服务
     */
    @Bean
    @ConditionalOnMissingBean
    public MessageService messageService() {
        log.info("初始化消息服务");
        return new MessageServiceImpl();
    }

    /**
     * 邮件服务
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(JavaMailSender.class)
    @ConditionalOnProperty(prefix = "fastweb.message.email", name = "enabled", havingValue = "true")
    public EmailService emailService(JavaMailSender mailSender, MessageProperties properties) {
        log.info("初始化邮件服务");
        return new EmailServiceImpl(mailSender, properties);
    }

    /**
     * 短信服务
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "fastweb.message.sms", name = "enabled", havingValue = "true")
    public SmsService smsService(MessageProperties properties) {
        log.info("初始化短信服务");
        return new SmsServiceImpl(properties);
    }
}