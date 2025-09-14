package com.company.fastweb.core.audit.config;

import com.company.fastweb.core.audit.aspect.AuditLogAspect;
import com.company.fastweb.core.audit.service.AuditService;
import com.company.fastweb.core.audit.service.impl.AuditServiceImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * 审计日志自动配置类
 *
 * @author FastWeb
 */
@AutoConfiguration
@EnableConfigurationProperties(AuditProperties.class)
@ConditionalOnProperty(prefix = "fastweb.audit", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableAspectJAutoProxy
@EnableAsync
@ComponentScan("com.company.fastweb.core.audit")
public class AuditAutoConfiguration {

    /**
     * 审计日志服务
     */
    @Bean
    public AuditService auditService() {
        return new AuditServiceImpl();
    }

    /**
     * 审计日志切面
     */
    @Bean
    public AuditLogAspect auditLogAspect(AuditService auditService, AuditProperties auditProperties) {
        return new AuditLogAspect(auditService, auditProperties);
    }

    /**
     * 审计日志异步执行器
     */
    @Bean("auditLogExecutor")
    @ConditionalOnProperty(prefix = "fastweb.audit", name = "async", havingValue = "true", matchIfMissing = true)
    public Executor auditLogExecutor(AuditProperties auditProperties) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        AuditProperties.ThreadPool threadPool = auditProperties.getThreadPool();
        
        executor.setCorePoolSize(threadPool.getCoreSize());
        executor.setMaxPoolSize(threadPool.getMaxSize());
        executor.setQueueCapacity(threadPool.getQueueCapacity());
        executor.setThreadNamePrefix(threadPool.getThreadNamePrefix());
        executor.setKeepAliveSeconds(threadPool.getKeepAliveSeconds());
        
        // 拒绝策略：调用者执行
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());
        
        // 等待任务完成后再关闭
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        
        executor.initialize();
        return executor;
    }
}