package com.company.fastweb.core.audit.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 审计日志配置属性
 *
 * @author FastWeb
 */
@ConfigurationProperties(prefix = "fastweb.audit")
public class AuditProperties {

    /**
     * 是否启用审计日志
     */
    private boolean enabled = true;

    /**
     * 是否异步记录审计日志
     */
    private boolean async = true;

    /**
     * 是否记录请求参数
     */
    private boolean logRequestParams = true;

    /**
     * 是否记录响应结果
     */
    private boolean logResponseData = false;

    /**
     * 是否记录异常信息
     */
    private boolean logException = true;

    /**
     * 参数过滤规则 - 敏感字段名称
     */
    private List<String> sensitiveFields = new ArrayList<>(List.of(
            "password", "passwd", "secret", "token", "key", 
            "credential", "auth", "authorization", "privateKey"
    ));

    /**
     * 排除的URL模式（不记录审计日志）
     */
    private List<String> excludePatterns = new ArrayList<>(List.of(
            "/actuator/**", "/swagger-ui/**", "/v3/api-docs/**",
            "/favicon.ico", "/static/**", "/public/**"
    ));

    /**
     * 排除的方法名模式
     */
    private List<String> excludeMethodPatterns = new ArrayList<>(List.of(
            "get*", "list*", "find*", "query*", "search*"
    ));

    /**
     * 审计日志保留天数
     */
    private int retentionDays = 90;

    /**
     * 最大参数长度（超过则截断）
     */
    private int maxParamLength = 1000;

    /**
     * 最大响应数据长度
     */
    private int maxResponseLength = 500;

    /**
     * 线程池配置
     */
    private ThreadPool threadPool = new ThreadPool();

    public static class ThreadPool {
        /**
         * 核心线程数
         */
        private int coreSize = 2;

        /**
         * 最大线程数
         */
        private int maxSize = 5;

        /**
         * 队列容量
         */
        private int queueCapacity = 100;

        /**
         * 线程名前缀
         */
        private String threadNamePrefix = "audit-log-";

        /**
         * 线程空闲时间（秒）
         */
        private int keepAliveSeconds = 60;

        // Getters and Setters
        public int getCoreSize() {
            return coreSize;
        }

        public void setCoreSize(int coreSize) {
            this.coreSize = coreSize;
        }

        public int getMaxSize() {
            return maxSize;
        }

        public void setMaxSize(int maxSize) {
            this.maxSize = maxSize;
        }

        public int getQueueCapacity() {
            return queueCapacity;
        }

        public void setQueueCapacity(int queueCapacity) {
            this.queueCapacity = queueCapacity;
        }

        public String getThreadNamePrefix() {
            return threadNamePrefix;
        }

        public void setThreadNamePrefix(String threadNamePrefix) {
            this.threadNamePrefix = threadNamePrefix;
        }

        public int getKeepAliveSeconds() {
            return keepAliveSeconds;
        }

        public void setKeepAliveSeconds(int keepAliveSeconds) {
            this.keepAliveSeconds = keepAliveSeconds;
        }
    }

    // Getters and Setters
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAsync() {
        return async;
    }

    public void setAsync(boolean async) {
        this.async = async;
    }

    public boolean isLogRequestParams() {
        return logRequestParams;
    }

    public void setLogRequestParams(boolean logRequestParams) {
        this.logRequestParams = logRequestParams;
    }

    public boolean isLogResponseData() {
        return logResponseData;
    }

    public void setLogResponseData(boolean logResponseData) {
        this.logResponseData = logResponseData;
    }

    public boolean isLogException() {
        return logException;
    }

    public void setLogException(boolean logException) {
        this.logException = logException;
    }

    public List<String> getSensitiveFields() {
        return sensitiveFields;
    }

    public void setSensitiveFields(List<String> sensitiveFields) {
        this.sensitiveFields = sensitiveFields;
    }

    public List<String> getExcludePatterns() {
        return excludePatterns;
    }

    public void setExcludePatterns(List<String> excludePatterns) {
        this.excludePatterns = excludePatterns;
    }

    public List<String> getExcludeMethodPatterns() {
        return excludeMethodPatterns;
    }

    public void setExcludeMethodPatterns(List<String> excludeMethodPatterns) {
        this.excludeMethodPatterns = excludeMethodPatterns;
    }

    public int getRetentionDays() {
        return retentionDays;
    }

    public void setRetentionDays(int retentionDays) {
        this.retentionDays = retentionDays;
    }

    public int getMaxParamLength() {
        return maxParamLength;
    }

    public void setMaxParamLength(int maxParamLength) {
        this.maxParamLength = maxParamLength;
    }

    public int getMaxResponseLength() {
        return maxResponseLength;
    }

    public void setMaxResponseLength(int maxResponseLength) {
        this.maxResponseLength = maxResponseLength;
    }

    public ThreadPool getThreadPool() {
        return threadPool;
    }

    public void setThreadPool(ThreadPool threadPool) {
        this.threadPool = threadPool;
    }
}