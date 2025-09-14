package com.company.fastweb.core.task.service.impl;

import com.company.fastweb.core.task.model.ScheduledTask;
import com.company.fastweb.core.task.model.TaskExecutionRecord;
import com.company.fastweb.core.task.model.TaskStatus;
import com.company.fastweb.core.task.model.TaskType;
import com.company.fastweb.core.task.service.TaskSchedulerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * 简单任务调度服务实现
 * 基于Spring的ScheduledExecutorService
 *
 * @author FastWeb
 */
@Service
public class SimpleTaskSchedulerService implements TaskSchedulerService {

    // 任务存储（实际应该使用数据库）
    private final Map<String, ScheduledTask> taskStore = new ConcurrentHashMap<>();
    private final Map<String, List<TaskExecutionRecord>> executionRecords = new ConcurrentHashMap<>();
    private final Map<String, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);
    private volatile boolean running = false;

    @Override
    public String createTask(ScheduledTask task) {
        try {
            if (task.getTaskId() == null) {
                task.setTaskId(UUID.randomUUID().toString());
            }
            task.setCreateTime(LocalDateTime.now());
            task.setUpdateTime(LocalDateTime.now());
            task.setExecuteCount(0L);
            task.setFailureCount(0L);
            
            if (task.getStatus() == null) {
                task.setStatus(TaskStatus.DISABLED);
            }

            taskStore.put(task.getTaskId(), task);
            
            // 如果任务是启用状态，立即调度
            if (task.getStatus() == TaskStatus.ENABLED) {
                scheduleTask(task);
            }

            System.out.println("创建任务成功: " + task.getTaskName());
            return task.getTaskId();
        } catch (Exception e) {
            System.err.println("创建任务失败: " + e.getMessage());
            return null;
        }
    }

    @Override
    public boolean updateTask(ScheduledTask task) {
        try {
            ScheduledTask existingTask = taskStore.get(task.getTaskId());
            if (existingTask == null) {
                return false;
            }

            // 停止现有调度
            stopTaskScheduling(task.getTaskId());

            // 更新任务信息
            task.setUpdateTime(LocalDateTime.now());
            taskStore.put(task.getTaskId(), task);

            // 如果任务是启用状态，重新调度
            if (task.getStatus() == TaskStatus.ENABLED) {
                scheduleTask(task);
            }

            System.out.println("更新任务成功: " + task.getTaskName());
            return true;
        } catch (Exception e) {
            System.err.println("更新任务失败: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteTask(String taskId) {
        try {
            ScheduledTask task = taskStore.get(taskId);
            if (task == null) {
                return false;
            }

            // 停止调度
            stopTaskScheduling(taskId);

            // 删除任务和执行记录
            taskStore.remove(taskId);
            executionRecords.remove(taskId);

            System.out.println("删除任务成功: " + task.getTaskName());
            return true;
        } catch (Exception e) {
            System.err.println("删除任务失败: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean startTask(String taskId) {
        try {
            ScheduledTask task = taskStore.get(taskId);
            if (task == null) {
                return false;
            }

            task.setStatus(TaskStatus.ENABLED);
            task.setUpdateTime(LocalDateTime.now());
            scheduleTask(task);

            System.out.println("启动任务成功: " + task.getTaskName());
            return true;
        } catch (Exception e) {
            System.err.println("启动任务失败: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean stopTask(String taskId) {
        try {
            ScheduledTask task = taskStore.get(taskId);
            if (task == null) {
                return false;
            }

            task.setStatus(TaskStatus.DISABLED);
            task.setUpdateTime(LocalDateTime.now());
            stopTaskScheduling(taskId);

            System.out.println("停止任务成功: " + task.getTaskName());
            return true;
        } catch (Exception e) {
            System.err.println("停止任务失败: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean pauseTask(String taskId) {
        try {
            ScheduledTask task = taskStore.get(taskId);
            if (task == null) {
                return false;
            }

            task.setStatus(TaskStatus.PAUSED);
            task.setUpdateTime(LocalDateTime.now());
            stopTaskScheduling(taskId);

            System.out.println("暂停任务成功: " + task.getTaskName());
            return true;
        } catch (Exception e) {
            System.err.println("暂停任务失败: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean resumeTask(String taskId) {
        try {
            ScheduledTask task = taskStore.get(taskId);
            if (task == null || task.getStatus() != TaskStatus.PAUSED) {
                return false;
            }

            task.setStatus(TaskStatus.ENABLED);
            task.setUpdateTime(LocalDateTime.now());
            scheduleTask(task);

            System.out.println("恢复任务成功: " + task.getTaskName());
            return true;
        } catch (Exception e) {
            System.err.println("恢复任务失败: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean executeTask(String taskId) {
        try {
            ScheduledTask task = taskStore.get(taskId);
            if (task == null) {
                return false;
            }

            // 异步执行任务
            CompletableFuture.runAsync(() -> executeTaskInternal(task));
            
            System.out.println("手动执行任务: " + task.getTaskName());
            return true;
        } catch (Exception e) {
            System.err.println("手动执行任务失败: " + e.getMessage());
            return false;
        }
    }

    @Override
    public ScheduledTask getTask(String taskId) {
        return taskStore.get(taskId);
    }

    @Override
    public List<ScheduledTask> listTasks(TaskStatus status, String taskGroup) {
        return taskStore.values().stream()
                .filter(task -> status == null || task.getStatus() == status)
                .filter(task -> taskGroup == null || taskGroup.equals(task.getTaskGroup()))
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .collect(Collectors.toList());
    }

    @Override
    public List<ScheduledTask> listAllTasks() {
        return new ArrayList<>(taskStore.values());
    }

    @Override
    public List<TaskExecutionRecord> getTaskExecutionRecords(String taskId, int limit) {
        List<TaskExecutionRecord> records = executionRecords.getOrDefault(taskId, new ArrayList<>());
        return records.stream()
                .sorted((a, b) -> b.getStartTime().compareTo(a.getStartTime()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getTaskStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalTasks = taskStore.size();
        long enabledTasks = taskStore.values().stream()
                .filter(task -> task.getStatus() == TaskStatus.ENABLED)
                .count();
        long runningTasks = taskStore.values().stream()
                .filter(task -> task.getStatus() == TaskStatus.RUNNING)
                .count();
        long pausedTasks = taskStore.values().stream()
                .filter(task -> task.getStatus() == TaskStatus.PAUSED)
                .count();

        stats.put("totalTasks", totalTasks);
        stats.put("enabledTasks", enabledTasks);
        stats.put("runningTasks", runningTasks);
        stats.put("pausedTasks", pausedTasks);
        stats.put("schedulerRunning", running);

        return stats;
    }

    @Override
    public boolean isValidCronExpression(String cronExpression) {
        try {
            CronExpression.parse(cronExpression);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public List<String> getNextExecutionTimes(String cronExpression, int count) {
        try {
            CronExpression cron = CronExpression.parse(cronExpression);
            List<String> times = new ArrayList<>();
            LocalDateTime next = LocalDateTime.now();
            
            for (int i = 0; i < count; i++) {
                next = cron.next(next);
                if (next != null) {
                    times.add(next.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                }
            }
            
            return times;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @Override
    public int cleanExecutionRecords(int retentionDays) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(retentionDays);
        int totalCleaned = 0;

        for (List<TaskExecutionRecord> records : executionRecords.values()) {
            int originalSize = records.size();
            records.removeIf(record -> record.getStartTime().isBefore(cutoffTime));
            totalCleaned += (originalSize - records.size());
        }

        return totalCleaned;
    }

    @Override
    public void startScheduler() {
        running = true;
        
        // 启动所有已启用的任务
        taskStore.values().stream()
                .filter(task -> task.getStatus() == TaskStatus.ENABLED)
                .forEach(this::scheduleTask);
        
        System.out.println("任务调度器已启动");
    }

    @Override
    public void stopScheduler() {
        running = false;
        
        // 停止所有调度任务
        scheduledTasks.values().forEach(future -> future.cancel(false));
        scheduledTasks.clear();
        
        System.out.println("任务调度器已停止");
    }

    @Override
    public boolean isSchedulerRunning() {
        return running;
    }

    /**
     * 调度任务
     */
    private void scheduleTask(ScheduledTask task) {
        if (!running) {
            return;
        }

        try {
            Runnable taskRunnable = () -> executeTaskInternal(task);
            ScheduledFuture<?> future = null;

            if (task.getTaskType() == TaskType.CRON && task.getCronExpression() != null) {
                // 对于Cron任务，我们需要计算下次执行时间
                future = scheduleCronTask(task, taskRunnable);
            } else if (task.getTaskType() == TaskType.FIXED_DELAY) {
                // 固定延迟任务（简化为每分钟执行一次）
                future = scheduler.scheduleWithFixedDelay(taskRunnable, 1, 1, TimeUnit.MINUTES);
            } else if (task.getTaskType() == TaskType.FIXED_RATE) {
                // 固定频率任务（简化为每分钟执行一次）
                future = scheduler.scheduleAtFixedRate(taskRunnable, 1, 1, TimeUnit.MINUTES);
            } else if (task.getTaskType() == TaskType.ONCE) {
                // 一次性任务
                future = scheduler.schedule(taskRunnable, 1, TimeUnit.SECONDS);
            }

            if (future != null) {
                scheduledTasks.put(task.getTaskId(), future);
            }
        } catch (Exception e) {
            System.err.println("调度任务失败: " + task.getTaskName() + ", " + e.getMessage());
        }
    }

    /**
     * 调度Cron任务（简化实现）
     */
    private ScheduledFuture<?> scheduleCronTask(ScheduledTask task, Runnable taskRunnable) {
        try {
            CronExpression cron = CronExpression.parse(task.getCronExpression());
            LocalDateTime next = cron.next(LocalDateTime.now());
            
            if (next != null) {
                long delay = java.time.Duration.between(LocalDateTime.now(), next).getSeconds();
                return scheduler.schedule(() -> {
                    taskRunnable.run();
                    // 递归调度下次执行
                    scheduleTask(task);
                }, delay, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            System.err.println("调度Cron任务失败: " + e.getMessage());
        }
        return null;
    }

    /**
     * 停止任务调度
     */
    private void stopTaskScheduling(String taskId) {
        ScheduledFuture<?> future = scheduledTasks.remove(taskId);
        if (future != null) {
            future.cancel(false);
        }
    }

    /**
     * 执行任务内部逻辑
     */
    private void executeTaskInternal(ScheduledTask task) {
        TaskExecutionRecord record = TaskExecutionRecord.builder()
                .recordId(UUID.randomUUID().toString())
                .taskId(task.getTaskId())
                .taskName(task.getTaskName())
                .status(TaskExecutionRecord.ExecutionStatus.RUNNING)
                .startTime(LocalDateTime.now())
                .serverHost(getServerHost())
                .tenantId(task.getTenantId())
                .build();

        try {
            // 更新任务状态
            task.setStatus(TaskStatus.RUNNING);
            task.setLastExecuteTime(LocalDateTime.now());
            task.setExecuteCount(task.getExecuteCount() + 1);

            // 记录执行开始
            addExecutionRecord(task.getTaskId(), record);

            // 模拟任务执行
            executeTaskJob(task);

            // 执行成功
            record.setStatus(TaskExecutionRecord.ExecutionStatus.SUCCESS);
            record.setEndTime(LocalDateTime.now());
            record.setDuration(java.time.Duration.between(record.getStartTime(), record.getEndTime()).toMillis());
            record.setResult("执行成功");

            task.setStatus(TaskStatus.ENABLED);
            task.setLastExecuteResult("执行成功");

            System.out.println("任务执行成功: " + task.getTaskName());

        } catch (Exception e) {
            // 执行失败
            record.setStatus(TaskExecutionRecord.ExecutionStatus.FAILURE);
            record.setEndTime(LocalDateTime.now());
            record.setDuration(java.time.Duration.between(record.getStartTime(), record.getEndTime()).toMillis());
            record.setErrorMessage(e.getMessage());
            record.setStackTrace(getStackTrace(e));

            task.setStatus(TaskStatus.ERROR);
            task.setFailureCount(task.getFailureCount() + 1);
            task.setLastExecuteResult("执行失败: " + e.getMessage());

            System.err.println("任务执行失败: " + task.getTaskName() + ", " + e.getMessage());
        }
    }

    /**
     * 执行具体的任务逻辑
     */
    private void executeTaskJob(ScheduledTask task) {
        // 这里应该根据任务配置执行具体的业务逻辑
        // 可以通过反射调用指定的类和方法，或者执行脚本等
        
        System.out.println("执行任务: " + task.getTaskName());
        
        // 模拟任务执行时间
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("任务被中断", e);
        }
    }

    /**
     * 添加执行记录
     */
    private void addExecutionRecord(String taskId, TaskExecutionRecord record) {
        executionRecords.computeIfAbsent(taskId, k -> new ArrayList<>()).add(record);
    }

    /**
     * 获取服务器主机名
     */
    private String getServerHost() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown";
        }
    }

    /**
     * 获取异常堆栈信息
     */
    private String getStackTrace(Exception e) {
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        e.printStackTrace(pw);
        return sw.toString();
    }
}