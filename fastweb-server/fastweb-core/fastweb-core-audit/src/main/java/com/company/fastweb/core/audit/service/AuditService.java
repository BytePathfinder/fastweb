package com.company.fastweb.core.audit.service;

import com.company.fastweb.core.audit.model.AuditLog;
import com.company.fastweb.core.audit.model.OperationResult;
import com.company.fastweb.core.audit.model.OperationType;
import com.company.fastweb.core.common.model.PageQuery;
import com.company.fastweb.core.common.model.PageResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 审计服务接口
 *
 * @author FastWeb
 */
public interface AuditService {

    /**
     * 记录审计日志
     *
     * @param auditLog 审计日志
     */
    void saveAuditLog(AuditLog auditLog);

    /**
     * 异步记录审计日志
     *
     * @param auditLog 审计日志
     */
    void saveAuditLogAsync(AuditLog auditLog);

    /**
     * 查询审计日志
     *
     * @param userId 用户ID
     * @param operationType 操作类型
     * @param module 模块
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param limit 限制数量
     * @return 审计日志列表
     */
    List<AuditLog> queryAuditLogs(String userId, OperationType operationType, String module,
                                  LocalDateTime startTime, LocalDateTime endTime, int limit);

    /**
     * 获取审计日志详情
     *
     * @param logId 日志ID
     * @return 审计日志
     */
    AuditLog getAuditLog(String logId);

    /**
     * 获取用户操作统计
     *
     * @param userId 用户ID
     * @param days 统计天数
     * @return 统计信息
     */
    Map<String, Object> getUserOperationStats(String userId, int days);

    /**
     * 获取系统操作统计
     *
     * @param days 统计天数
     * @return 统计信息
     */
    Map<String, Object> getSystemOperationStats(int days);

    /**
     * 获取模块操作统计
     *
     * @param module 模块名称
     * @param days 统计天数
     * @return 统计信息
     */
    Map<String, Object> getModuleOperationStats(String module, int days);

    /**
     * 清理过期审计日志
     *
     * @param retentionDays 保留天数
     * @return 清理数量
     */
    int cleanExpiredLogs(int retentionDays);

    /**
     * 导出审计日志
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param format 导出格式（CSV、EXCEL等）
     * @return 导出文件路径
     */
    String exportAuditLogs(LocalDateTime startTime, LocalDateTime endTime, String format);

    /**
     * 记录登录日志
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param clientIp 客户端IP
     * @param userAgent 用户代理
     * @param result 登录结果
     * @param errorMessage 错误信息
     */
    void recordLoginLog(String userId, String username, String clientIp, String userAgent,
                       OperationResult result, String errorMessage);

    /**
     * 记录登出日志
     *
     * @param userId 用户ID
     * @param username 用户名
     * @param clientIp 客户端IP
     */
    void recordLogoutLog(String userId, String username, String clientIp);

    /**
     * 记录数据变更日志
     *
     * @param operationType 操作类型
     * @param module 模块
     * @param function 功能
     * @param beforeData 变更前数据
     * @param afterData 变更后数据
     * @param changedFields 变更字段
     */
    void recordDataChangeLog(OperationType operationType, String module, String function,
                           String beforeData, String afterData, String changedFields);

    /**
     * 分页查询审计日志
     *
     * @param pageQuery 分页参数
     * @param username 用户名
     * @param operationType 操作类型
     * @param module 模块
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分页结果
     */
    PageResult<AuditLog> getAuditLogs(PageQuery pageQuery, String username, OperationType operationType,
                                     String module, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据ID查询审计日志
     *
     * @param id 日志ID
     * @return 审计日志
     */
    AuditLog getAuditLogById(Long id);

    /**
     * 根据用户查询审计日志
     *
     * @param username 用户名
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    PageResult<AuditLog> getAuditLogsByUser(String username, PageQuery pageQuery);

    /**
     * 获取统计信息
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计信息
     */
    Map<String, Object> getStatistics(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取操作趋势
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param intervalType 间隔类型
     * @return 趋势数据
     */
    List<Map<String, Object>> getOperationTrends(LocalDateTime startTime, LocalDateTime endTime, String intervalType);

    /**
     * 导出审计日志
     *
     * @param username 用户名
     * @param operationType 操作类型
     * @param module 模块
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 导出路径
     */
    String exportAuditLogs(String username, OperationType operationType, String module,
                          LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 清理历史日志
     *
     * @param retentionDays 保留天数
     * @return 清理数量
     */
    int cleanHistoryLogs(int retentionDays);
}