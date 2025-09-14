package com.company.fastweb.core.monitor.config;

import com.company.fastweb.core.monitor.service.MonitorService;
import com.company.fastweb.core.monitor.service.impl.MonitorServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/**
 * 监控模块自动配置
 *
 * @author FastWeb
 */
@AutoConfiguration
@EnableConfigurationProperties(MonitorProperties.class)
@ConditionalOnProperty(prefix = "fastweb.monitor", name = "enabled", havingValue = "true", matchIfMissing = true)
@ComponentScan(basePackages = "com.company.fastweb.core.monitor")
public class MonitorAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MonitorService monitorService() {
        return new MonitorServiceImpl();
    }
}