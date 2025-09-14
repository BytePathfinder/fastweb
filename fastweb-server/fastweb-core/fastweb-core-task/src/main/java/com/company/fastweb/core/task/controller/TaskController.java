package com.company.fastweb.core.task.controller;

import com.company.fastweb.core.task.model.ScheduledTask;
import com.company.fastweb.core.task.model.TaskExecutionRecord;
import com.company.fastweb.core.task.model.TaskStatus;
import com.company.fastweb.core.task.service.TaskSchedulerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 任务调度管理控制器
 *
 * @author FastWeb
 */
@RestController
@RequestMapping("/api/admin/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskSchedulerService taskSchedulerService;

    /**
     * 创建定时任务
     */
    @PostMapping
    public ResponseEntity<String> createTask(@RequestBody ScheduledTask task) {
        String taskId = taskSchedulerService.createTask(task);
        return ResponseEntity.ok(taskId);
    }

    /**
     * 更新定时任务
     */
    @PutMapping("/{taskId}")
    public ResponseEntity<Boolean> updateTask(@PathVariable String taskId, @RequestBody ScheduledTask task) {
        task.setTaskId(taskId);
        boolean success = taskSchedulerService.updateTask(task);
        return ResponseEntity.ok(success);
    }

    /**
     * 删除定时任务
     */
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Boolean> deleteTask(@PathVariable String taskId) {
        boolean success = taskSchedulerService.deleteTask(taskId);
        return ResponseEntity.ok(success);
    }

    /**
     * 启动任务
     */
    @PostMapping("/{taskId}/start")
    public ResponseEntity<Boolean> startTask(@PathVariable String taskId) {
        boolean success = taskSchedulerService.startTask(taskId);
        return ResponseEntity.ok(success);
    }

    /**
     * 停止任务
     */
    @PostMapping("/{taskId}/stop")
    public ResponseEntity<Boolean> stopTask(@PathVariable String taskId) {
        boolean success = taskSchedulerService.stopTask(taskId);
        return ResponseEntity.ok(success);
    }

    /**
     * 暂停任务
     */
    @PostMapping("/{taskId}/pause")
    public ResponseEntity<Boolean> pauseTask(@PathVariable String taskId) {
        boolean success = taskSchedulerService.pauseTask(taskId);
        return ResponseEntity.ok(success);
    }

    /**
     * 恢复任务
     */
    @PostMapping("/{taskId}/resume")
    public ResponseEntity<Boolean> resumeTask(@PathVariable String taskId) {
        boolean success = taskSchedulerService.resumeTask(taskId);
        return ResponseEntity.ok(success);
    }

    /**
     * 手动执行任务
     */
    @PostMapping("/{taskId}/execute")
    public ResponseEntity<Boolean> executeTask(@PathVariable String taskId) {
        boolean success = taskSchedulerService.executeTask(taskId);
        return ResponseEntity.ok(success);
    }

    /**
     * 获取任务详情
     */
    @GetMapping("/{taskId}")
    public ResponseEntity<ScheduledTask> getTask(@PathVariable String taskId) {
        ScheduledTask task = taskSchedulerService.getTask(taskId);
        return task != null ? ResponseEntity.ok(task) : ResponseEntity.notFound().build();
    }

    /**
     * 查询任务列表
     */
    @GetMapping
    public ResponseEntity<List<ScheduledTask>> listTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) String taskGroup) {
        List<ScheduledTask> tasks = taskSchedulerService.listTasks(status, taskGroup);
        return ResponseEntity.ok(tasks);
    }

    /**
     * 获取任务执行记录
     */
    @GetMapping("/{taskId}/records")
    public ResponseEntity<List<TaskExecutionRecord>> getTaskExecutionRecords(
            @PathVariable String taskId,
            @RequestParam(defaultValue = "50") int limit) {
        List<TaskExecutionRecord> records = taskSchedulerService.getTaskExecutionRecords(taskId, limit);
        return ResponseEntity.ok(records);
    }

    /**
     * 获取任务统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getTaskStatistics() {
        Map<String, Object> stats = taskSchedulerService.getTaskStatistics();
        return ResponseEntity.ok(stats);
    }

    /**
     * 验证Cron表达式
     */
    @GetMapping("/cron/validate")
    public ResponseEntity<Boolean> validateCronExpression(@RequestParam String cronExpression) {
        boolean valid = taskSchedulerService.isValidCronExpression(cronExpression);
        return ResponseEntity.ok(valid);
    }

    /**
     * 获取Cron表达式的下次执行时间
     */
    @GetMapping("/cron/next-times")
    public ResponseEntity<List<String>> getNextExecutionTimes(
            @RequestParam String cronExpression,
            @RequestParam(defaultValue = "5") int count) {
        List<String> times = taskSchedulerService.getNextExecutionTimes(cronExpression, count);
        return ResponseEntity.ok(times);
    }

    /**
     * 启动调度器
     */
    @PostMapping("/scheduler/start")
    public ResponseEntity<String> startScheduler() {
        taskSchedulerService.startScheduler();
        return ResponseEntity.ok("调度器已启动");
    }

    /**
     * 停止调度器
     */
    @PostMapping("/scheduler/stop")
    public ResponseEntity<String> stopScheduler() {
        taskSchedulerService.stopScheduler();
        return ResponseEntity.ok("调度器已停止");
    }

    /**
     * 获取调度器状态
     */
    @GetMapping("/scheduler/status")
    public ResponseEntity<Map<String, Object>> getSchedulerStatus() {
        Map<String, Object> status = Map.of(
                "running", taskSchedulerService.isSchedulerRunning(),
                "timestamp", System.currentTimeMillis()
        );
        return ResponseEntity.ok(status);
    }

    /**
     * 清理执行记录
     */
    @DeleteMapping("/records/cleanup")
    public ResponseEntity<Integer> cleanExecutionRecords(
            @RequestParam(defaultValue = "30") int retentionDays) {
        int cleanedCount = taskSchedulerService.cleanExecutionRecords(retentionDays);
        return ResponseEntity.ok(cleanedCount);
    }
}