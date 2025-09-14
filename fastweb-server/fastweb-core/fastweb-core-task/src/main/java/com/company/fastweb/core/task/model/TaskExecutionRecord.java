package com.company.fastweb.core.task.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 任务执行记录
 *
 * @author FastWeb
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskExecutionRecord {

    /**
     * 记录ID
     */
    private String recordId;

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 执行状态
     */
    private ExecutionStatus status;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 执行耗时（毫秒）
     */
    private Long duration;

    /**
     * 执行结果
     */
    private String result;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 异常堆栈
     */
    private String stackTrace;

    /**
     * 执行服务器
     */
    private String serverHost;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 执行状态枚举
     */
    public enum ExecutionStatus {
        RUNNING("running", "执行中"),
        SUCCESS("success", "成功"),
        FAILURE("failure", "失败"),
        TIMEOUT("timeout", "超时"),
        CANCELLED("cancelled", "已取消");

        private final String code;
        private final String description;

        ExecutionStatus(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }
}