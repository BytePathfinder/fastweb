package com.company.fastweb.core.task.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 任务调度配置属性
 *
 * @author FastWeb
 */
@Data
@ConfigurationProperties(prefix = "fastweb.task")
public class TaskProperties {

    /**
     * 是否启用任务调度
     */
    private boolean enabled = true;

    /**
     * 是否自动启动调度器
     */
    private boolean autoStart = true;

    /**
     * 线程池大小
     */
    private int threadPoolSize = 10;

    /**
     * 任务执行超时时间（秒）
     */
    private long executionTimeout = 300;

    /**
     * 执行记录保留天数
     */
    private int recordRetentionDays = 30;

    /**
     * 是否允许任务并发执行
     */
    private boolean allowConcurrentExecution = false;

    /**
     * 任务失败重试次数
     */
    private int maxRetries = 3;

    /**
     * 重试间隔（秒）
     */
    private int retryInterval = 60;

    /**
     * 是否启用任务持久化
     */
    private boolean persistenceEnabled = false;

    /**
     * 数据库配置
     */
    private DatabaseConfig database = new DatabaseConfig();

    @Data
    public static class DatabaseConfig {
        /**
         * 表前缀
         */
        private String tablePrefix = "fw_task_";

        /**
         * 是否自动创建表
         */
        private boolean autoCreateTables = true;

        /**
         * 数据源名称
         */
        private String dataSourceName = "primary";
    }
}