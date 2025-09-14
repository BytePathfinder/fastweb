package com.company.fastweb.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * FastWeb应用启动类
 * 
 * @author FastWeb
 */
@EnableAsync
@EnableCaching
@EnableTransactionManagement
@SpringBootApplication(scanBasePackages = "com.company.fastweb")
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}