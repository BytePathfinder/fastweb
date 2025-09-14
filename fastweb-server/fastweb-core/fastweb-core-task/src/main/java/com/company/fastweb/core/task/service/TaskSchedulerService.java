package com.company.fastweb.core.task.service;

import com.company.fastweb.core.task.model.ScheduledTask;
import com.company.fastweb.core.task.model.TaskExecutionRecord;
import com.company.fastweb.core.task.model.TaskStatus;

import java.util.List;
import java.util.Map;

/**
 * 任务调度服务接口
 *
 * @author FastWeb
 */
public interface TaskSchedulerService {

    /**
     * 创建定时任务
     *
     * @param task 任务信息
     * @return 任务ID
     */
    String createTask(ScheduledTask task);

    /**
     * 更新定时任务
     *
     * @param task 任务信息
     * @return 是否成功
     */
    boolean updateTask(ScheduledTask task);

    /**
     * 删除定时任务
     *
     * @param taskId 任务ID
     * @return 是否成功
     */
    boolean deleteTask(String taskId);

    /**
     * 启动任务
     *
     * @param taskId 任务ID
     * @return 是否成功
     */
    boolean startTask(String taskId);

    /**
     * 停止任务
     *
     * @param taskId 任务ID
     * @return 是否成功
     */
    boolean stopTask(String taskId);

    /**
     * 暂停任务
     *
     * @param taskId 任务ID
     * @return 是否成功
     */
    boolean pauseTask(String taskId);

    /**
     * 恢复任务
     *
     * @param taskId 任务ID
     * @return 是否成功
     */
    boolean resumeTask(String taskId);

    /**
     * 手动执行任务
     *
     * @param taskId 任务ID
     * @return 是否成功
     */
    boolean executeTask(String taskId);

    /**
     * 获取任务详情
     *
     * @param taskId 任务ID
     * @return 任务信息
     */
    ScheduledTask getTask(String taskId);

    /**
     * 查询任务列表
     *
     * @param status 任务状态（可选）
     * @param taskGroup 任务分组（可选）
     * @return 任务列表
     */
    List<ScheduledTask> listTasks(TaskStatus status, String taskGroup);

    /**
     * 查询所有任务
     *
     * @return 任务列表
     */
    List<ScheduledTask> listAllTasks();

    /**
     * 获取任务执行记录
     *
     * @param taskId 任务ID
     * @param limit 限制数量
     * @return 执行记录列表
     */
    List<TaskExecutionRecord> getTaskExecutionRecords(String taskId, int limit);

    /**
     * 获取任务统计信息
     *
     * @return 统计信息
     */
    Map<String, Object> getTaskStatistics();

    /**
     * 检查Cron表达式是否有效
     *
     * @param cronExpression Cron表达式
     * @return 是否有效
     */
    boolean isValidCronExpression(String cronExpression);

    /**
     * 获取Cron表达式的下次执行时间
     *
     * @param cronExpression Cron表达式
     * @param count 获取数量
     * @return 执行时间列表
     */
    List<String> getNextExecutionTimes(String cronExpression, int count);

    /**
     * 清理执行记录
     *
     * @param retentionDays 保留天数
     * @return 清理数量
     */
    int cleanExecutionRecords(int retentionDays);

    /**
     * 启动调度器
     */
    void startScheduler();

    /**
     * 停止调度器
     */
    void stopScheduler();

    /**
     * 调度器是否运行中
     *
     * @return 是否运行中
     */
    boolean isSchedulerRunning();
}