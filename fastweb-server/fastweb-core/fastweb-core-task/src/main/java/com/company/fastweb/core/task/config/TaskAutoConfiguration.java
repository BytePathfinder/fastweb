package com.company.fastweb.core.task.config;

import com.company.fastweb.core.task.service.TaskSchedulerService;
import com.company.fastweb.core.task.service.impl.SimpleTaskSchedulerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/**
 * 任务调度自动配置
 *
 * @author FastWeb
 */
@AutoConfiguration
@EnableConfigurationProperties(TaskProperties.class)
@ConditionalOnProperty(prefix = "fastweb.task", name = "enabled", havingValue = "true", matchIfMissing = true)
@ComponentScan(basePackages = "com.company.fastweb.core.task")
public class TaskAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public TaskSchedulerService taskSchedulerService() {
        return new SimpleTaskSchedulerService();
    }
}