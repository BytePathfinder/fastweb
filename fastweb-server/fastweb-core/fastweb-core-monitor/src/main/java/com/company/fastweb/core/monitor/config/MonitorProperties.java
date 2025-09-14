package com.company.fastweb.core.monitor.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 监控配置属性
 *
 * @author FastWeb
 */
@Data
@ConfigurationProperties(prefix = "fastweb.monitor")
public class MonitorProperties {

    /**
     * 是否启用监控
     */
    private boolean enabled = true;

    /**
     * 数据收集间隔（秒）
     */
    private int collectInterval = 60;

    /**
     * 历史数据保留天数
     */
    private int retentionDays = 7;

    /**
     * 最大历史记录数
     */
    private int maxHistorySize = 1440;

    /**
     * 是否自动启动监控
     */
    private boolean autoStart = true;

    /**
     * 告警配置
     */
    private AlertConfig alert = new AlertConfig();

    /**
     * 健康检查配置
     */
    private HealthConfig health = new HealthConfig();

    @Data
    public static class AlertConfig {
        /**
         * 是否启用告警
         */
        private boolean enabled = false;

        /**
         * CPU使用率告警阈值
         */
        private double cpuThreshold = 80.0;

        /**
         * 内存使用率告警阈值
         */
        private double memoryThreshold = 80.0;

        /**
         * 磁盘使用率告警阈值
         */
        private double diskThreshold = 90.0;

        /**
         * 告警通知间隔（分钟）
         */
        private int notifyInterval = 15;
    }

    @Data
    public static class HealthConfig {
        /**
         * 健康检查间隔（秒）
         */
        private int checkInterval = 30;

        /**
         * 组件响应超时时间（毫秒）
         */
        private long timeout = 5000;

        /**
         * 是否启用详细检查
         */
        private boolean detailed = true;
    }
}