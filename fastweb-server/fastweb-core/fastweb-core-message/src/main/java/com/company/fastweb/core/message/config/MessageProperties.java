package com.company.fastweb.core.message.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 消息配置属性
 *
 * @author FastWeb
 */
@Data
@ConfigurationProperties(prefix = "fastweb.message")
public class MessageProperties {

    /**
     * 是否启用消息服务
     */
    private boolean enabled = true;

    /**
     * 默认重试次数
     */
    private int defaultMaxRetries = 3;

    /**
     * 消息过期天数
     */
    private int expiredDays = 30;

    /**
     * 邮件配置
     */
    private EmailConfig email = new EmailConfig();

    /**
     * 短信配置
     */
    private SmsConfig sms = new SmsConfig();

    /**
     * 推送配置
     */
    private PushConfig push = new PushConfig();

    /**
     * 站内消息配置
     */
    private InternalConfig internal = new InternalConfig();

    @Data
    public static class EmailConfig {
        /**
         * 是否启用邮件
         */
        private boolean enabled = false;

        /**
         * SMTP服务器
         */
        private String host;

        /**
         * 端口
         */
        private int port = 587;

        /**
         * 用户名
         */
        private String username;

        /**
         * 密码
         */
        private String password;

        /**
         * 发件人
         */
        private String from;

        /**
         * 是否启用TLS
         */
        private boolean enableTls = true;
    }

    @Data
    public static class SmsConfig {
        /**
         * 是否启用短信
         */
        private boolean enabled = false;

        /**
         * 短信供应商
         */
        private String provider = "aliyun";

        /**
         * Access Key
         */
        private String accessKey;

        /**
         * Secret Key
         */
        private String secretKey;

        /**
         * 短信签名
         */
        private String signName;

        /**
         * 默认模板
         */
        private String defaultTemplate;
    }

    @Data
    public static class PushConfig {
        /**
         * 是否启用推送
         */
        private boolean enabled = false;

        /**
         * 推送供应商
         */
        private String provider = "jpush";

        /**
         * App Key
         */
        private String appKey;

        /**
         * Master Secret
         */
        private String masterSecret;

        /**
         * 是否生产环境
         */
        private boolean production = false;
    }

    @Data
    public static class InternalConfig {
        /**
         * 是否启用站内消息
         */
        private boolean enabled = true;

        /**
         * 消息保留天数
         */
        private int retentionDays = 90;

        /**
         * 每页消息数量
         */
        private int pageSize = 20;
    }
}