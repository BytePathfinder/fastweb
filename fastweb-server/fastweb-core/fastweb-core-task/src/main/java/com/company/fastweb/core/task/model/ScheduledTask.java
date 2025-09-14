package com.company.fastweb.core.task.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 定时任务实体
 *
 * @author FastWeb
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledTask {

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 任务分组
     */
    private String taskGroup;

    /**
     * 任务描述
     */
    private String description;

    /**
     * 任务类型
     */
    private TaskType taskType;

    /**
     * 任务状态
     */
    private TaskStatus status;

    /**
     * Cron表达式
     */
    private String cronExpression;

    /**
     * 任务执行类
     */
    private String jobClass;

    /**
     * 任务方法名
     */
    private String methodName;

    /**
     * 任务参数
     */
    private Map<String, Object> parameters;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 下次执行时间
     */
    private LocalDateTime nextExecuteTime;

    /**
     * 上次执行时间
     */
    private LocalDateTime lastExecuteTime;

    /**
     * 执行次数
     */
    private Long executeCount;

    /**
     * 失败次数
     */
    private Long failureCount;

    /**
     * 最大重试次数
     */
    private Integer maxRetries;

    /**
     * 是否允许并发执行
     */
    private Boolean concurrent;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建者
     */
    private String creator;

    /**
     * 最后执行结果
     */
    private String lastExecuteResult;

    /**
     * 租户ID
     */
    private String tenantId;
}