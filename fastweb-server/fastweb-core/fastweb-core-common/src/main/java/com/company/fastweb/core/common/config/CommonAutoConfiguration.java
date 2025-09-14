package com.company.fastweb.core.common.config;

import com.company.fastweb.core.common.util.ConfigUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.core.env.Environment;

/**
 * Common模块自动配置
 *
 * @author FastWeb
 */
@Slf4j
@AutoConfiguration
@ComponentScan(basePackages = "com.company.fastweb.core.common")
public class CommonAutoConfiguration implements ApplicationListener<ApplicationReadyEvent> {

    @Autowired
    private Environment environment;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        // 初始化配置工具类
        ConfigUtils.setEnvironment(environment);
        
        log.info("FastWeb Common 模块初始化完成");
        log.info("当前激活的配置文件: {}", String.join(",", environment.getActiveProfiles()));
    }
}