package com.company.fastweb.core.monitor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 应用健康状态
 *
 * @author FastWeb
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthStatus {

    /**
     * 整体健康状态
     */
    private Status status;

    /**
     * 检查时间
     */
    private LocalDateTime checkTime;

    /**
     * 应用名称
     */
    private String application;

    /**
     * 应用版本
     */
    private String version;

    /**
     * 启动时间
     */
    private LocalDateTime startTime;

    /**
     * 运行时长 (秒)
     */
    private Long uptime;

    /**
     * 各组件健康状态
     */
    private Map<String, ComponentHealth> components;

    /**
     * 详细信息
     */
    private Map<String, Object> details;

    /**
     * 健康状态枚举
     */
    public enum Status {
        UP("健康"),
        DOWN("不健康"),
        UNKNOWN("未知");

        private final String description;

        Status(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 组件健康状态
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComponentHealth {
        /**
         * 组件状态
         */
        private Status status;

        /**
         * 组件名称
         */
        private String name;

        /**
         * 状态描述
         */
        private String description;

        /**
         * 检查时间
         */
        private LocalDateTime checkTime;

        /**
         * 响应时间 (ms)
         */
        private Long responseTime;

        /**
         * 详细信息
         */
        private Map<String, Object> details;
    }
}