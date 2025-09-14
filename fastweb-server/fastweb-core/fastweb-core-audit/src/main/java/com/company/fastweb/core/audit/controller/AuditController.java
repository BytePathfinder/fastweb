package com.company.fastweb.core.audit.controller;

import com.company.fastweb.core.audit.model.AuditLog;
import com.company.fastweb.core.audit.model.OperationType;
import com.company.fastweb.core.audit.service.AuditService;
import com.company.fastweb.core.common.model.ApiResult;
import com.company.fastweb.core.common.model.PageQuery;
import com.company.fastweb.core.common.model.PageResult;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 审计日志管理控制器
 *
 * @author FastWeb
 */
@RestController
@RequestMapping("/api/audit")
public class AuditController {

    @Autowired
    private AuditService auditService;

    /**
     * 分页查询审计日志
     */
    @GetMapping("/logs")
    public ApiResult<PageResult<AuditLog>> getLogs(
            PageQuery pageQuery,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) OperationType operationType,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        PageResult<AuditLog> result = auditService.getAuditLogs(
                pageQuery, username, operationType, module, startTime, endTime);
        return ApiResult.success("查询成功", result);
    }

    /**
     * 根据ID查询审计日志详情
     */
    @GetMapping("/logs/{id}")
    public ApiResult<AuditLog> getLogById(@PathVariable @NotNull Long id) {
        AuditLog auditLog = auditService.getAuditLogById(id);
        return ApiResult.success("查询成功", auditLog);
    }

    /**
     * 根据用户查询审计日志
     */
    @GetMapping("/logs/user/{username}")
    public ApiResult<PageResult<AuditLog>> getLogsByUser(
            @PathVariable String username,
            PageQuery pageQuery) {
        PageResult<AuditLog> result = auditService.getAuditLogsByUser(username, pageQuery);
        return ApiResult.success("查询成功", result);
    }

    /**
     * 获取操作统计信息
     */
    @GetMapping("/statistics")
    public ApiResult<Map<String, Object>> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        Map<String, Object> statistics = auditService.getStatistics(startTime, endTime);
        return ApiResult.success("查询成功", statistics);
    }

    /**
     * 获取操作趋势数据
     */
    @GetMapping("/trends")
    public ApiResult<List<Map<String, Object>>> getTrends(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "day") String intervalType) {
        
        List<Map<String, Object>> trends = auditService.getOperationTrends(startTime, endTime, intervalType);
        return ApiResult.success("查询成功", trends);
    }

    /**
     * 导出审计日志
     */
    @PostMapping("/export")
    public ApiResult<String> exportLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) OperationType operationType,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        String exportPath = auditService.exportAuditLogs(username, operationType, module, startTime, endTime);
        return ApiResult.success("导出成功", exportPath);
    }

    /**
     * 清理历史审计日志
     */
    @DeleteMapping("/clean")
    public ApiResult<Integer> cleanHistoryLogs(@RequestParam(defaultValue = "90") int retentionDays) {
        int cleanedCount = auditService.cleanHistoryLogs(retentionDays);
        return ApiResult.success("清理完成", cleanedCount);
    }
}