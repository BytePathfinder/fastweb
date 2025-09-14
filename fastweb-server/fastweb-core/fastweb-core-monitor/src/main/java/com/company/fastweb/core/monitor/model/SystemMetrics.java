package com.company.fastweb.core.monitor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 系统监控指标
 *
 * @author FastWeb
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemMetrics {

    /**
     * 指标时间戳
     */
    private LocalDateTime timestamp;

    /**
     * CPU使用率 (%)
     */
    private Double cpuUsage;

    /**
     * 内存使用率 (%)
     */
    private Double memoryUsage;

    /**
     * 内存总量 (MB)
     */
    private Long totalMemory;

    /**
     * 已使用内存 (MB)
     */
    private Long usedMemory;

    /**
     * 可用内存 (MB)
     */
    private Long freeMemory;

    /**
     * 磁盘使用率 (%)
     */
    private Double diskUsage;

    /**
     * 磁盘总空间 (GB)
     */
    private Long totalDiskSpace;

    /**
     * 已使用磁盘空间 (GB)
     */
    private Long usedDiskSpace;

    /**
     * 可用磁盘空间 (GB)
     */
    private Long freeDiskSpace;

    /**
     * 系统负载
     */
    private Double systemLoad;

    /**
     * 活跃线程数
     */
    private Integer activeThreads;

    /**
     * JVM堆内存使用率 (%)
     */
    private Double heapMemoryUsage;

    /**
     * JVM非堆内存使用率 (%)
     */
    private Double nonHeapMemoryUsage;

    /**
     * GC次数
     */
    private Long gcCount;

    /**
     * GC总时间 (ms)
     */
    private Long gcTime;

    /**
     * 类加载数量
     */
    private Integer loadedClassCount;

    /**
     * 数据库连接池活跃连接数
     */
    private Integer activeConnections;

    /**
     * 数据库连接池空闲连接数
     */
    private Integer idleConnections;

    /**
     * Redis连接池活跃连接数
     */
    private Integer redisActiveConnections;

    /**
     * 当前请求数
     */
    private Long currentRequests;

    /**
     * 总请求数
     */
    private Long totalRequests;

    /**
     * 错误请求数
     */
    private Long errorRequests;

    /**
     * 平均响应时间 (ms)
     */
    private Double avgResponseTime;
}