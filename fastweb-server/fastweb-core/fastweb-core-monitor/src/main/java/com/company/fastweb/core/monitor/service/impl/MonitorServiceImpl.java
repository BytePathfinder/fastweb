package com.company.fastweb.core.monitor.service.impl;

import com.company.fastweb.core.monitor.model.HealthStatus;
import com.company.fastweb.core.monitor.model.SystemMetrics;
import com.company.fastweb.core.monitor.service.MonitorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.lang.management.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 系统监控服务实现
 *
 * @author FastWeb
 */
@Service
public class MonitorServiceImpl implements MonitorService {

    private final MemoryMXBean memoryBean;
    private final OperatingSystemMXBean osBean;
    private final ThreadMXBean threadBean;
    private final RuntimeMXBean runtimeBean;
    private final ClassLoadingMXBean classLoadingBean;
    private final List<GarbageCollectorMXBean> gcBeans;

    // 历史数据存储（实际应该使用数据库或时序数据库）
    private final Queue<SystemMetrics> metricsHistory = new ConcurrentLinkedQueue<>();
    private final int maxHistorySize = 1440; // 24小时，每分钟一个点
    
    private ScheduledExecutorService scheduler;
    private boolean monitoring = false;
    private LocalDateTime startTime;

    public MonitorServiceImpl() {
        this.memoryBean = ManagementFactory.getMemoryMXBean();
        this.osBean = ManagementFactory.getOperatingSystemMXBean();
        this.threadBean = ManagementFactory.getThreadMXBean();
        this.runtimeBean = ManagementFactory.getRuntimeMXBean();
        this.classLoadingBean = ManagementFactory.getClassLoadingMXBean();
        this.gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        this.startTime = LocalDateTime.now();
    }

    @Override
    public SystemMetrics getCurrentMetrics() {
        try {
            MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
            MemoryUsage nonHeapUsage = memoryBean.getNonHeapMemoryUsage();
            
            double cpuUsage = 0.0;
            if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                cpuUsage = ((com.sun.management.OperatingSystemMXBean) osBean).getProcessCpuLoad() * 100;
            }

            double systemLoad = osBean.getSystemLoadAverage();
            
            long totalMemory = heapUsage.getMax() / (1024 * 1024); // MB
            long usedMemory = heapUsage.getUsed() / (1024 * 1024); // MB
            long freeMemory = totalMemory - usedMemory;
            
            double memoryUsage = (double) usedMemory / totalMemory * 100;
            double heapMemoryUsage = (double) heapUsage.getUsed() / heapUsage.getMax() * 100;
            double nonHeapMemoryUsage = (double) nonHeapUsage.getUsed() / nonHeapUsage.getMax() * 100;

            // GC统计
            long totalGcCount = 0;
            long totalGcTime = 0;
            for (GarbageCollectorMXBean gcBean : gcBeans) {
                totalGcCount += gcBean.getCollectionCount();
                totalGcTime += gcBean.getCollectionTime();
            }

            return SystemMetrics.builder()
                    .timestamp(LocalDateTime.now())
                    .cpuUsage(cpuUsage)
                    .memoryUsage(memoryUsage)
                    .totalMemory(totalMemory)
                    .usedMemory(usedMemory)
                    .freeMemory(freeMemory)
                    .systemLoad(systemLoad)
                    .activeThreads(threadBean.getThreadCount())
                    .heapMemoryUsage(heapMemoryUsage)
                    .nonHeapMemoryUsage(nonHeapMemoryUsage)
                    .gcCount(totalGcCount)
                    .gcTime(totalGcTime)
                    .loadedClassCount(classLoadingBean.getLoadedClassCount())
                    .build();
        } catch (Exception e) {
            System.err.println("获取系统指标失败: " + e.getMessage());
            return null;
        }
    }

    @Override
    public List<SystemMetrics> getHistoryMetrics(int minutes) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(minutes);
        return metricsHistory.stream()
                .filter(metrics -> metrics.getTimestamp().isAfter(cutoffTime))
                .sorted((a, b) -> a.getTimestamp().compareTo(b.getTimestamp()))
                .toList();
    }

    @Override
    public HealthStatus getHealthStatus() {
        Map<String, HealthStatus.ComponentHealth> components = new HashMap<>();
        
        // 检查JVM健康状态
        components.put("jvm", checkJvmHealth());
        
        // 检查内存健康状态
        components.put("memory", checkMemoryHealth());
        
        // 检查磁盘健康状态
        components.put("disk", checkDiskHealth());

        // 确定整体状态
        HealthStatus.Status overallStatus = components.values().stream()
                .anyMatch(comp -> comp.getStatus() == HealthStatus.Status.DOWN) 
                ? HealthStatus.Status.DOWN : HealthStatus.Status.UP;

        Map<String, Object> details = new HashMap<>();
        details.put("uptime", runtimeBean.getUptime());
        details.put("startTime", new Date(runtimeBean.getStartTime()));

        return HealthStatus.builder()
                .status(overallStatus)
                .checkTime(LocalDateTime.now())
                .application("FastWeb")
                .version("1.0.0")
                .startTime(startTime)
                .uptime(runtimeBean.getUptime() / 1000)
                .components(components)
                .details(details)
                .build();
    }

    @Override
    public HealthStatus.ComponentHealth checkComponentHealth(String componentName) {
        return switch (componentName.toLowerCase()) {
            case "jvm" -> checkJvmHealth();
            case "memory" -> checkMemoryHealth();
            case "disk" -> checkDiskHealth();
            default -> HealthStatus.ComponentHealth.builder()
                    .status(HealthStatus.Status.UNKNOWN)
                    .name(componentName)
                    .description("未知组件")
                    .checkTime(LocalDateTime.now())
                    .build();
        };
    }

    @Override
    public Map<String, Object> getJvmInfo() {
        Map<String, Object> jvmInfo = new HashMap<>();
        
        jvmInfo.put("name", runtimeBean.getVmName());
        jvmInfo.put("version", runtimeBean.getVmVersion());
        jvmInfo.put("vendor", runtimeBean.getVmVendor());
        jvmInfo.put("startTime", new Date(runtimeBean.getStartTime()));
        jvmInfo.put("uptime", runtimeBean.getUptime());
        jvmInfo.put("inputArguments", runtimeBean.getInputArguments());
        
        // 内存信息
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        MemoryUsage nonHeapUsage = memoryBean.getNonHeapMemoryUsage();
        
        Map<String, Object> memory = new HashMap<>();
        memory.put("heap", Map.of(
                "init", heapUsage.getInit(),
                "used", heapUsage.getUsed(),
                "committed", heapUsage.getCommitted(),
                "max", heapUsage.getMax()
        ));
        memory.put("nonHeap", Map.of(
                "init", nonHeapUsage.getInit(),
                "used", nonHeapUsage.getUsed(),
                "committed", nonHeapUsage.getCommitted(),
                "max", nonHeapUsage.getMax()
        ));
        jvmInfo.put("memory", memory);
        
        // 线程信息
        Map<String, Object> threads = new HashMap<>();
        threads.put("total", threadBean.getThreadCount());
        threads.put("daemon", threadBean.getDaemonThreadCount());
        threads.put("peak", threadBean.getPeakThreadCount());
        threads.put("totalStarted", threadBean.getTotalStartedThreadCount());
        jvmInfo.put("threads", threads);
        
        // GC信息
        List<Map<String, Object>> gcs = new ArrayList<>();
        for (GarbageCollectorMXBean gcBean : gcBeans) {
            Map<String, Object> gc = new HashMap<>();
            gc.put("name", gcBean.getName());
            gc.put("collectionCount", gcBean.getCollectionCount());
            gc.put("collectionTime", gcBean.getCollectionTime());
            gcs.add(gc);
        }
        jvmInfo.put("garbageCollectors", gcs);
        
        return jvmInfo;
    }

    @Override
    public Map<String, Object> getApplicationInfo() {
        Map<String, Object> appInfo = new HashMap<>();
        appInfo.put("name", "FastWeb");
        appInfo.put("version", "1.0.0");
        appInfo.put("description", "FastWeb企业级Web开发框架");
        appInfo.put("startTime", startTime);
        appInfo.put("uptime", System.currentTimeMillis() - runtimeBean.getStartTime());
        return appInfo;
    }

    @Override
    public Map<String, Object> getEnvironmentInfo() {
        Map<String, Object> envInfo = new HashMap<>();
        
        // 操作系统信息
        Map<String, Object> os = new HashMap<>();
        os.put("name", osBean.getName());
        os.put("version", osBean.getVersion());
        os.put("arch", osBean.getArch());
        os.put("processors", osBean.getAvailableProcessors());
        envInfo.put("os", os);
        
        // Java信息
        Map<String, Object> java = new HashMap<>();
        java.put("version", System.getProperty("java.version"));
        java.put("vendor", System.getProperty("java.vendor"));
        java.put("home", System.getProperty("java.home"));
        envInfo.put("java", java);
        
        // 系统属性
        Properties props = System.getProperties();
        Map<String, String> systemProps = new HashMap<>();
        systemProps.put("user.name", props.getProperty("user.name"));
        systemProps.put("user.home", props.getProperty("user.home"));
        systemProps.put("user.dir", props.getProperty("user.dir"));
        systemProps.put("file.encoding", props.getProperty("file.encoding"));
        systemProps.put("user.timezone", props.getProperty("user.timezone"));
        envInfo.put("system", systemProps);
        
        return envInfo;
    }

    @Override
    public Map<String, Object> getPerformanceStats() {
        Map<String, Object> stats = new HashMap<>();
        
        SystemMetrics current = getCurrentMetrics();
        if (current != null) {
            stats.put("cpu", current.getCpuUsage());
            stats.put("memory", current.getMemoryUsage());
            stats.put("heap", current.getHeapMemoryUsage());
            stats.put("threads", current.getActiveThreads());
            stats.put("loadedClasses", current.getLoadedClassCount());
            stats.put("gcCount", current.getGcCount());
            stats.put("gcTime", current.getGcTime());
        }
        
        return stats;
    }

    @Override
    public int cleanHistoryData(int retentionDays) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(retentionDays);
        int originalSize = metricsHistory.size();
        metricsHistory.removeIf(metrics -> metrics.getTimestamp().isBefore(cutoffTime));
        return originalSize - metricsHistory.size();
    }

    @Override
    public void startMonitoring() {
        if (!monitoring) {
            scheduler = Executors.newScheduledThreadPool(1);
            scheduler.scheduleAtFixedRate(this::collectMetrics, 0, 1, TimeUnit.MINUTES);
            monitoring = true;
            System.out.println("系统监控已启动");
        }
    }

    @Override
    public void stopMonitoring() {
        if (monitoring && scheduler != null) {
            scheduler.shutdown();
            monitoring = false;
            System.out.println("系统监控已停止");
        }
    }

    @Override
    public boolean isMonitoring() {
        return monitoring;
    }

    /**
     * 收集系统指标
     */
    private void collectMetrics() {
        try {
            SystemMetrics metrics = getCurrentMetrics();
            if (metrics != null) {
                metricsHistory.offer(metrics);
                
                // 保持历史数据大小
                while (metricsHistory.size() > maxHistorySize) {
                    metricsHistory.poll();
                }
            }
        } catch (Exception e) {
            System.err.println("收集系统指标异常: " + e.getMessage());
        }
    }

    /**
     * 检查JVM健康状态
     */
    private HealthStatus.ComponentHealth checkJvmHealth() {
        long startTime = System.currentTimeMillis();
        
        try {
            MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
            double heapUsagePercent = (double) heapUsage.getUsed() / heapUsage.getMax() * 100;
            
            HealthStatus.Status status = heapUsagePercent > 90 ? 
                    HealthStatus.Status.DOWN : HealthStatus.Status.UP;
            
            Map<String, Object> details = new HashMap<>();
            details.put("heapUsage", heapUsagePercent);
            details.put("threadCount", threadBean.getThreadCount());
            
            return HealthStatus.ComponentHealth.builder()
                    .status(status)
                    .name("JVM")
                    .description(status == HealthStatus.Status.UP ? "JVM运行正常" : "JVM内存使用率过高")
                    .checkTime(LocalDateTime.now())
                    .responseTime(System.currentTimeMillis() - startTime)
                    .details(details)
                    .build();
        } catch (Exception e) {
            return HealthStatus.ComponentHealth.builder()
                    .status(HealthStatus.Status.DOWN)
                    .name("JVM")
                    .description("JVM检查异常: " + e.getMessage())
                    .checkTime(LocalDateTime.now())
                    .responseTime(System.currentTimeMillis() - startTime)
                    .build();
        }
    }

    /**
     * 检查内存健康状态
     */
    private HealthStatus.ComponentHealth checkMemoryHealth() {
        long startTime = System.currentTimeMillis();
        
        try {
            MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
            double usagePercent = (double) heapUsage.getUsed() / heapUsage.getMax() * 100;
            
            HealthStatus.Status status;
            String description;
            
            if (usagePercent > 95) {
                status = HealthStatus.Status.DOWN;
                description = "内存使用率严重过高";
            } else if (usagePercent > 80) {
                status = HealthStatus.Status.DOWN;
                description = "内存使用率过高";
            } else {
                status = HealthStatus.Status.UP;
                description = "内存使用正常";
            }
            
            Map<String, Object> details = new HashMap<>();
            details.put("usagePercent", usagePercent);
            details.put("usedMemory", heapUsage.getUsed() / (1024 * 1024) + "MB");
            details.put("maxMemory", heapUsage.getMax() / (1024 * 1024) + "MB");
            
            return HealthStatus.ComponentHealth.builder()
                    .status(status)
                    .name("Memory")
                    .description(description)
                    .checkTime(LocalDateTime.now())
                    .responseTime(System.currentTimeMillis() - startTime)
                    .details(details)
                    .build();
        } catch (Exception e) {
            return HealthStatus.ComponentHealth.builder()
                    .status(HealthStatus.Status.DOWN)
                    .name("Memory")
                    .description("内存检查异常: " + e.getMessage())
                    .checkTime(LocalDateTime.now())
                    .responseTime(System.currentTimeMillis() - startTime)
                    .build();
        }
    }

    /**
     * 检查磁盘健康状态
     */
    private HealthStatus.ComponentHealth checkDiskHealth() {
        long startTime = System.currentTimeMillis();
        
        try {
            java.io.File root = new java.io.File("/");
            long totalSpace = root.getTotalSpace();
            long freeSpace = root.getFreeSpace();
            double usagePercent = (double) (totalSpace - freeSpace) / totalSpace * 100;
            
            HealthStatus.Status status = usagePercent > 90 ? 
                    HealthStatus.Status.DOWN : HealthStatus.Status.UP;
            
            Map<String, Object> details = new HashMap<>();
            details.put("usagePercent", usagePercent);
            details.put("totalSpace", totalSpace / (1024 * 1024 * 1024) + "GB");
            details.put("freeSpace", freeSpace / (1024 * 1024 * 1024) + "GB");
            
            return HealthStatus.ComponentHealth.builder()
                    .status(status)
                    .name("Disk")
                    .description(status == HealthStatus.Status.UP ? "磁盘空间充足" : "磁盘空间不足")
                    .checkTime(LocalDateTime.now())
                    .responseTime(System.currentTimeMillis() - startTime)
                    .details(details)
                    .build();
        } catch (Exception e) {
            return HealthStatus.ComponentHealth.builder()
                    .status(HealthStatus.Status.DOWN)
                    .name("Disk")
                    .description("磁盘检查异常: " + e.getMessage())
                    .checkTime(LocalDateTime.now())
                    .responseTime(System.currentTimeMillis() - startTime)
                    .build();
        }
    }
}