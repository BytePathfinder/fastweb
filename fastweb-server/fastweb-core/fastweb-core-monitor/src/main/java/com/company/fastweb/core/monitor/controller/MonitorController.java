package com.company.fastweb.core.monitor.controller;

import com.company.fastweb.core.monitor.model.HealthStatus;
import com.company.fastweb.core.monitor.model.SystemMetrics;
import com.company.fastweb.core.monitor.service.MonitorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统监控控制器
 *
 * @author FastWeb
 */
@RestController
@RequestMapping("/api/admin/monitor")
@RequiredArgsConstructor
public class MonitorController {

    private final MonitorService monitorService;

    /**
     * 获取当前系统指标
     */
    @GetMapping("/metrics/current")
    public ResponseEntity<SystemMetrics> getCurrentMetrics() {
        SystemMetrics metrics = monitorService.getCurrentMetrics();
        return ResponseEntity.ok(metrics);
    }

    /**
     * 获取历史系统指标
     */
    @GetMapping("/metrics/history")
    public ResponseEntity<List<SystemMetrics>> getHistoryMetrics(
            @RequestParam(defaultValue = "60") int minutes) {
        List<SystemMetrics> metrics = monitorService.getHistoryMetrics(minutes);
        return ResponseEntity.ok(metrics);
    }

    /**
     * 获取应用健康状态
     */
    @GetMapping("/health")
    public ResponseEntity<HealthStatus> getHealthStatus() {
        HealthStatus health = monitorService.getHealthStatus();
        return ResponseEntity.ok(health);
    }

    /**
     * 检查特定组件健康状态
     */
    @GetMapping("/health/{componentName}")
    public ResponseEntity<HealthStatus.ComponentHealth> checkComponentHealth(
            @PathVariable String componentName) {
        HealthStatus.ComponentHealth health = monitorService.checkComponentHealth(componentName);
        return ResponseEntity.ok(health);
    }

    /**
     * 获取JVM信息
     */
    @GetMapping("/jvm")
    public ResponseEntity<Map<String, Object>> getJvmInfo() {
        Map<String, Object> jvmInfo = monitorService.getJvmInfo();
        return ResponseEntity.ok(jvmInfo);
    }

    /**
     * 获取应用信息
     */
    @GetMapping("/application")
    public ResponseEntity<Map<String, Object>> getApplicationInfo() {
        Map<String, Object> appInfo = monitorService.getApplicationInfo();
        return ResponseEntity.ok(appInfo);
    }

    /**
     * 获取环境信息
     */
    @GetMapping("/environment")
    public ResponseEntity<Map<String, Object>> getEnvironmentInfo() {
        Map<String, Object> envInfo = monitorService.getEnvironmentInfo();
        return ResponseEntity.ok(envInfo);
    }

    /**
     * 获取性能统计
     */
    @GetMapping("/performance")
    public ResponseEntity<Map<String, Object>> getPerformanceStats() {
        Map<String, Object> stats = monitorService.getPerformanceStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * 开始监控
     */
    @PostMapping("/start")
    public ResponseEntity<String> startMonitoring() {
        monitorService.startMonitoring();
        return ResponseEntity.ok("监控已启动");
    }

    /**
     * 停止监控
     */
    @PostMapping("/stop")
    public ResponseEntity<String> stopMonitoring() {
        monitorService.stopMonitoring();
        return ResponseEntity.ok("监控已停止");
    }

    /**
     * 检查监控状态
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getMonitoringStatus() {
        Map<String, Object> status = Map.of(
                "monitoring", monitorService.isMonitoring(),
                "timestamp", System.currentTimeMillis()
        );
        return ResponseEntity.ok(status);
    }

    /**
     * 清理历史数据
     */
    @DeleteMapping("/cleanup")
    public ResponseEntity<Integer> cleanHistoryData(
            @RequestParam(defaultValue = "7") int retentionDays) {
        int cleanedCount = monitorService.cleanHistoryData(retentionDays);
        return ResponseEntity.ok(cleanedCount);
    }
}