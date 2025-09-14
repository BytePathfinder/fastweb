package com.company.fastweb.core.audit.service.impl;

import com.company.fastweb.core.audit.model.AuditLog;
import com.company.fastweb.core.audit.model.OperationResult;
import com.company.fastweb.core.audit.model.OperationType;
import com.company.fastweb.core.audit.service.AuditService;
import com.company.fastweb.core.common.model.PageQuery;
import com.company.fastweb.core.common.model.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 审计服务实现类
 *
 * @author FastWeb
 */
@Service
public class AuditServiceImpl implements AuditService {

    // 审计日志存储（实际应该使用数据库）
    private final Map<String, AuditLog> auditLogStore = new ConcurrentHashMap<>();

    @Override
    public void saveAuditLog(AuditLog auditLog) {
        try {
            if (auditLog.getLogId() == null) {
                auditLog.setLogId(UUID.randomUUID().toString());
            }
            if (auditLog.getOperationTime() == null) {
                auditLog.setOperationTime(LocalDateTime.now());
            }
            
            auditLogStore.put(auditLog.getLogId(), auditLog);
            System.out.println("审计日志记录成功: " + auditLog.getDescription());
        } catch (Exception e) {
            System.err.println("记录审计日志失败: " + e.getMessage());
        }
    }

    @Override
    @Async
    public void saveAuditLogAsync(AuditLog auditLog) {
        saveAuditLog(auditLog);
    }

    @Override
    public List<AuditLog> queryAuditLogs(String userId, OperationType operationType, String module,
                                        LocalDateTime startTime, LocalDateTime endTime, int limit) {
        return auditLogStore.values().stream()
                .filter(log -> userId == null || userId.equals(log.getUserId()))
                .filter(log -> operationType == null || operationType == log.getOperationType())
                .filter(log -> module == null || module.equals(log.getModule()))
                .filter(log -> startTime == null || log.getOperationTime().isAfter(startTime))
                .filter(log -> endTime == null || log.getOperationTime().isBefore(endTime))
                .sorted((a, b) -> b.getOperationTime().compareTo(a.getOperationTime()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public AuditLog getAuditLog(String logId) {
        return auditLogStore.get(logId);
    }

    @Override
    public Map<String, Object> getUserOperationStats(String userId, int days) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        List<AuditLog> userLogs = auditLogStore.values().stream()
                .filter(log -> userId.equals(log.getUserId()))
                .filter(log -> log.getOperationTime().isAfter(startTime))
                .collect(Collectors.toList());

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOperations", userLogs.size());
        stats.put("successOperations", userLogs.stream().filter(log -> log.getResult() == OperationResult.SUCCESS).count());
        stats.put("failureOperations", userLogs.stream().filter(log -> log.getResult() == OperationResult.FAILURE).count());
        
        // 按操作类型统计
        Map<OperationType, Long> operationTypeStats = userLogs.stream()
                .collect(Collectors.groupingBy(AuditLog::getOperationType, Collectors.counting()));
        stats.put("operationTypeStats", operationTypeStats);
        
        // 按模块统计
        Map<String, Long> moduleStats = userLogs.stream()
                .collect(Collectors.groupingBy(AuditLog::getModule, Collectors.counting()));
        stats.put("moduleStats", moduleStats);

        return stats;
    }

    @Override
    public Map<String, Object> getSystemOperationStats(int days) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        List<AuditLog> systemLogs = auditLogStore.values().stream()
                .filter(log -> log.getOperationTime().isAfter(startTime))
                .collect(Collectors.toList());

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOperations", systemLogs.size());
        stats.put("totalUsers", systemLogs.stream().map(AuditLog::getUserId).distinct().count());
        
        // 按日期统计
        Map<String, Long> dailyStats = systemLogs.stream()
                .collect(Collectors.groupingBy(
                        log -> log.getOperationTime().toLocalDate().toString(),
                        Collectors.counting()
                ));
        stats.put("dailyStats", dailyStats);
        
        // 按操作类型统计
        Map<OperationType, Long> operationTypeStats = systemLogs.stream()
                .collect(Collectors.groupingBy(AuditLog::getOperationType, Collectors.counting()));
        stats.put("operationTypeStats", operationTypeStats);
        
        // 按结果统计
        Map<OperationResult, Long> resultStats = systemLogs.stream()
                .collect(Collectors.groupingBy(AuditLog::getResult, Collectors.counting()));
        stats.put("resultStats", resultStats);

        return stats;
    }

    @Override
    public Map<String, Object> getModuleOperationStats(String module, int days) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        List<AuditLog> moduleLogs = auditLogStore.values().stream()
                .filter(log -> module.equals(log.getModule()))
                .filter(log -> log.getOperationTime().isAfter(startTime))
                .collect(Collectors.toList());

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOperations", moduleLogs.size());
        stats.put("totalUsers", moduleLogs.stream().map(AuditLog::getUserId).distinct().count());
        
        // 按功能统计
        Map<String, Long> functionStats = moduleLogs.stream()
                .collect(Collectors.groupingBy(AuditLog::getFunction, Collectors.counting()));
        stats.put("functionStats", functionStats);
        
        // 按操作类型统计
        Map<OperationType, Long> operationTypeStats = moduleLogs.stream()
                .collect(Collectors.groupingBy(AuditLog::getOperationType, Collectors.counting()));
        stats.put("operationTypeStats", operationTypeStats);

        return stats;
    }

    @Override
    public int cleanExpiredLogs(int retentionDays) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(retentionDays);
        List<String> expiredLogIds = auditLogStore.values().stream()
                .filter(log -> log.getOperationTime().isBefore(cutoffTime))
                .map(AuditLog::getLogId)
                .collect(Collectors.toList());

        for (String logId : expiredLogIds) {
            auditLogStore.remove(logId);
        }

        System.out.println("清理过期审计日志: " + expiredLogIds.size() + " 条");
        return expiredLogIds.size();
    }

    @Override
    public String exportAuditLogs(LocalDateTime startTime, LocalDateTime endTime, String format) {
        List<AuditLog> exportLogs = auditLogStore.values().stream()
                .filter(log -> log.getOperationTime().isAfter(startTime))
                .filter(log -> log.getOperationTime().isBefore(endTime))
                .sorted((a, b) -> a.getOperationTime().compareTo(b.getOperationTime()))
                .collect(Collectors.toList());

        // 这里应该实现实际的导出逻辑
        String fileName = "audit_logs_" + System.currentTimeMillis() + "." + format.toLowerCase();
        System.out.println("导出审计日志: " + exportLogs.size() + " 条，文件: " + fileName);
        
        return fileName;
    }

    @Override
    public void recordLoginLog(String userId, String username, String clientIp, String userAgent,
                              OperationResult result, String errorMessage) {
        AuditLog loginLog = AuditLog.builder()
                .operationType(OperationType.LOGIN)
                .module("系统管理")
                .function("用户登录")
                .description("用户登录系统")
                .result(result)
                .userId(userId)
                .username(username)
                .clientIp(clientIp)
                .userAgent(userAgent)
                .operationTime(LocalDateTime.now())
                .errorMessage(errorMessage)
                .build();

        saveAuditLogAsync(loginLog);
    }

    @Override
    public void recordLogoutLog(String userId, String username, String clientIp) {
        AuditLog logoutLog = AuditLog.builder()
                .operationType(OperationType.LOGOUT)
                .module("系统管理")
                .function("用户登出")
                .description("用户退出系统")
                .result(OperationResult.SUCCESS)
                .userId(userId)
                .username(username)
                .clientIp(clientIp)
                .operationTime(LocalDateTime.now())
                .build();

        saveAuditLogAsync(logoutLog);
    }

    @Override
    public void recordDataChangeLog(OperationType operationType, String module, String function,
                                   String beforeData, String afterData, String changedFields) {
        AuditLog changeLog = AuditLog.builder()
                .operationType(operationType)
                .module(module)
                .function(function)
                .description("数据变更操作")
                .result(OperationResult.SUCCESS)
                .beforeData(beforeData)
                .afterData(afterData)
                .changedFields(changedFields)
                .operationTime(LocalDateTime.now())
                .build();

        saveAuditLogAsync(changeLog);
    }

    @Override
    public PageResult<AuditLog> getAuditLogs(PageQuery pageQuery, String username, OperationType operationType,
                                           String module, LocalDateTime startTime, LocalDateTime endTime) {
        List<AuditLog> filteredLogs = auditLogStore.values().stream()
                .filter(log -> username == null || username.equals(log.getUsername()))
                .filter(log -> operationType == null || operationType == log.getOperationType())
                .filter(log -> module == null || module.equals(log.getModule()))
                .filter(log -> startTime == null || log.getOperationTime().isAfter(startTime))
                .filter(log -> endTime == null || log.getOperationTime().isBefore(endTime))
                .sorted((a, b) -> b.getOperationTime().compareTo(a.getOperationTime()))
                .collect(Collectors.toList());

        // 分页处理
        int total = filteredLogs.size();
        int pageSize = pageQuery.getPageSize();
        int pageNum = pageQuery.getPageNum();
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, total);
        
        List<AuditLog> pageData = startIndex < total ? 
                filteredLogs.subList(startIndex, endIndex) : new ArrayList<>();

        return PageResult.<AuditLog>builder()
                .records(pageData)
                .total((long) total)
                .size((long) pageSize)
                .current((long) pageNum)
                .pages((long) Math.ceil((double) total / pageSize))
                .build();
    }

    @Override
    public AuditLog getAuditLogById(Long id) {
        return auditLogStore.values().stream()
                .filter(log -> id.toString().equals(log.getLogId()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public PageResult<AuditLog> getAuditLogsByUser(String username, PageQuery pageQuery) {
        return getAuditLogs(pageQuery, username, null, null, null, null);
    }

    @Override
    public Map<String, Object> getStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        List<AuditLog> logs = auditLogStore.values().stream()
                .filter(log -> startTime == null || log.getOperationTime().isAfter(startTime))
                .filter(log -> endTime == null || log.getOperationTime().isBefore(endTime))
                .collect(Collectors.toList());

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOperations", logs.size());
        stats.put("totalUsers", logs.stream().map(AuditLog::getUserId).distinct().count());
        
        // 按操作类型统计
        Map<String, Long> operationTypeStats = logs.stream()
                .collect(Collectors.groupingBy(
                        log -> log.getOperationType().name(),
                        Collectors.counting()
                ));
        stats.put("operationTypeStats", operationTypeStats);
        
        // 按结果统计
        Map<String, Long> resultStats = logs.stream()
                .collect(Collectors.groupingBy(
                        log -> log.getResult().name(),
                        Collectors.counting()
                ));
        stats.put("resultStats", resultStats);
        
        // 按模块统计
        Map<String, Long> moduleStats = logs.stream()
                .filter(log -> log.getModule() != null)
                .collect(Collectors.groupingBy(AuditLog::getModule, Collectors.counting()));
        stats.put("moduleStats", moduleStats);

        return stats;
    }

    @Override
    public List<Map<String, Object>> getOperationTrends(LocalDateTime startTime, LocalDateTime endTime, String intervalType) {
        List<AuditLog> logs = auditLogStore.values().stream()
                .filter(log -> log.getOperationTime().isAfter(startTime))
                .filter(log -> log.getOperationTime().isBefore(endTime))
                .sorted((a, b) -> a.getOperationTime().compareTo(b.getOperationTime()))
                .collect(Collectors.toList());

        List<Map<String, Object>> trends = new ArrayList<>();
        DateTimeFormatter formatter;
        
        switch (intervalType.toLowerCase()) {
            case "hour":
                formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00");
                break;
            case "month":
                formatter = DateTimeFormatter.ofPattern("yyyy-MM");
                break;
            default: // day
                formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                break;
        }
        
        Map<String, Long> trendData = logs.stream()
                .collect(Collectors.groupingBy(
                        log -> log.getOperationTime().format(formatter),
                        Collectors.counting()
                ));
        
        for (Map.Entry<String, Long> entry : trendData.entrySet()) {
            Map<String, Object> trend = new HashMap<>();
            trend.put("time", entry.getKey());
            trend.put("count", entry.getValue());
            trends.add(trend);
        }
        
        return trends;
    }

    @Override
    public String exportAuditLogs(String username, OperationType operationType, String module,
                                 LocalDateTime startTime, LocalDateTime endTime) {
        List<AuditLog> exportLogs = auditLogStore.values().stream()
                .filter(log -> username == null || username.equals(log.getUsername()))
                .filter(log -> operationType == null || operationType == log.getOperationType())
                .filter(log -> module == null || module.equals(log.getModule()))
                .filter(log -> startTime == null || log.getOperationTime().isAfter(startTime))
                .filter(log -> endTime == null || log.getOperationTime().isBefore(endTime))
                .sorted((a, b) -> a.getOperationTime().compareTo(b.getOperationTime()))
                .collect(Collectors.toList());

        // 生成导出文件路径
        String fileName = "audit_logs_" + System.currentTimeMillis() + ".xlsx";
        String exportPath = "/tmp/exports/" + fileName;
        
        // 这里应该实现实际的Excel导出逻辑
        System.out.println("导出审计日志: " + exportLogs.size() + " 条，文件: " + exportPath);
        
        return exportPath;
    }

    @Override
    public int cleanHistoryLogs(int retentionDays) {
        return cleanExpiredLogs(retentionDays);
    }
}