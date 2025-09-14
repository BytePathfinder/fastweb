package com.company.fastweb.core.audit.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 审计日志实体
 *
 * @author FastWeb
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    /**
     * 日志ID
     */
    private String logId;

    /**
     * 操作类型
     */
    private OperationType operationType;

    /**
     * 操作模块
     */
    private String module;

    /**
     * 操作功能
     */
    private String function;

    /**
     * 操作描述
     */
    private String description;

    /**
     * 操作结果
     */
    private OperationResult result;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 用户真实姓名
     */
    private String realName;

    /**
     * 请求URL
     */
    private String requestUrl;

    /**
     * 请求方法
     */
    private String requestMethod;

    /**
     * 请求参数
     */
    private String requestParams;

    /**
     * 请求头信息
     */
    private Map<String, String> requestHeaders;

    /**
     * 响应数据
     */
    private String responseData;

    /**
     * 响应状态码
     */
    private Integer responseStatus;

    /**
     * 客户端IP
     */
    private String clientIp;

    /**
     * 用户代理
     */
    private String userAgent;

    /**
     * 操作时间
     */
    private LocalDateTime operationTime;

    /**
     * 执行耗时（毫秒）
     */
    private Long duration;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 异常堆栈
     */
    private String stackTrace;

    /**
     * 业务数据
     */
    private Map<String, Object> businessData;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 操作前数据
     */
    private String beforeData;

    /**
     * 操作后数据
     */
    private String afterData;

    /**
     * 数据变更字段
     */
    private String changedFields;

    /**
     * 设备信息
     */
    private String deviceInfo;

    /**
     * 地理位置
     */
    private String location;
}