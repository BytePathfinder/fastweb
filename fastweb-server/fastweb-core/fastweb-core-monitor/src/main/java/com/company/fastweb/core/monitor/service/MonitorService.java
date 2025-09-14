package com.company.fastweb.core.monitor.service;

import com.company.fastweb.core.monitor.model.HealthStatus;
import com.company.fastweb.core.monitor.model.SystemMetrics;

import java.util.List;
import java.util.Map;

/**
 * 系统监控服务接口
 *
 * @author FastWeb
 */
public interface MonitorService {

    /**
     * 获取当前系统指标
     *
     * @return 系统指标
     */
    SystemMetrics getCurrentMetrics();

    /**
     * 获取历史系统指标
     *
     * @param minutes 过去多少分钟
     * @return 历史指标列表
     */
    List<SystemMetrics> getHistoryMetrics(int minutes);

    /**
     * 获取应用健康状态
     *
     * @return 健康状态
     */
    HealthStatus getHealthStatus();

    /**
     * 检查特定组件健康状态
     *
     * @param componentName 组件名称
     * @return 组件健康状态
     */
    HealthStatus.ComponentHealth checkComponentHealth(String componentName);

    /**
     * 获取JVM信息
     *
     * @return JVM信息
     */
    Map<String, Object> getJvmInfo();

    /**
     * 获取应用信息
     *
     * @return 应用信息
     */
    Map<String, Object> getApplicationInfo();

    /**
     * 获取环境信息
     *
     * @return 环境信息
     */
    Map<String, Object> getEnvironmentInfo();

    /**
     * 获取性能统计
     *
     * @return 性能统计
     */
    Map<String, Object> getPerformanceStats();

    /**
     * 清理历史监控数据
     *
     * @param retentionDays 保留天数
     * @return 清理的记录数
     */
    int cleanHistoryData(int retentionDays);

    /**
     * 开始监控
     */
    void startMonitoring();

    /**
     * 停止监控
     */
    void stopMonitoring();

    /**
     * 监控是否正在运行
     *
     * @return 是否运行中
     */
    boolean isMonitoring();
}