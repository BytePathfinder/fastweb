package com.company.fastweb.core.cache.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 缓存统计数据传输对象
 *
 * @author FastWeb
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CacheStatisticsDTO {

    /**
     * 缓存类型（redis/local）
     */
    private String cacheType;

    /**
     * 总键数量
     */
    private Long totalKeys;

    /**
     * 已使用内存（字节）
     */
    private Long usedMemory;

    /**
     * 最大内存（字节）
     */
    private Long maxMemory;

    /**
     * 内存使用率
     */
    private Double memoryUsageRate;

    /**
     * 命中次数
     */
    private Long hitCount;

    /**
     * 未命中次数
     */
    private Long missCount;

    /**
     * 命中率
     */
    private Double hitRate;

    /**
     * 连接数
     */
    private Integer connectionCount;

    /**
     * 运行时间（秒）
     */
    private Long uptime;

    /**
     * 统计时间
     */
    private LocalDateTime statisticsTime;

    /**
     * 服务状态
     */
    private String status;

    /**
     * 获取格式化的内存使用率
     */
    public String getFormattedMemoryUsageRate() {
        if (memoryUsageRate == null) {
            return "0.00%";
        }
        return String.format("%.2f%%", memoryUsageRate * 100);
    }

    /**
     * 获取格式化的命中率
     */
    public String getFormattedHitRate() {
        if (hitRate == null) {
            return "0.00%";
        }
        return String.format("%.2f%%", hitRate * 100);
    }

    /**
     * 获取格式化的已使用内存
     */
    public String getFormattedUsedMemory() {
        if (usedMemory == null || usedMemory == 0) {
            return "0 B";
        }
        return formatMemorySize(usedMemory);
    }

    /**
     * 获取格式化的最大内存
     */
    public String getFormattedMaxMemory() {
        if (maxMemory == null || maxMemory == 0) {
            return "0 B";
        }
        return formatMemorySize(maxMemory);
    }

    /**
     * 获取格式化的运行时间
     */
    public String getFormattedUptime() {
        if (uptime == null || uptime == 0) {
            return "0s";
        }
        
        long days = uptime / 86400;
        long hours = (uptime % 86400) / 3600;
        long minutes = (uptime % 3600) / 60;
        long seconds = uptime % 60;
        
        StringBuilder sb = new StringBuilder();
        if (days > 0) {
            sb.append(days).append("d ");
        }
        if (hours > 0) {
            sb.append(hours).append("h ");
        }
        if (minutes > 0) {
            sb.append(minutes).append("m ");
        }
        if (seconds > 0 || sb.length() == 0) {
            sb.append(seconds).append("s");
        }
        
        return sb.toString().trim();
    }

    /**
     * 格式化内存大小
     */
    private String formatMemorySize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", bytes / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
        }
    }
}