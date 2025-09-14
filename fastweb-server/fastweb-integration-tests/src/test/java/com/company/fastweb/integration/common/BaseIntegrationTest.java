package com.company.fastweb.integration.common;

import org.junit.jupiter.api.BeforeAll;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * 集成测试基础类
 * 提供通用的测试环境配置和工具方法
 * 
 * @author FastWeb
 */
@FastWebIntegrationTest
public abstract class BaseIntegrationTest {

    @LocalServerPort
    protected int port;

    protected TestRestTemplate restTemplate = new TestRestTemplate();

    // MySQL容器
    protected static final MySQLContainer<?> mysql = new MySQLContainer<>(DockerImageName.parse("mysql:8.0"))
            .withDatabaseName("fastweb_test")
            .withUsername("test")
            .withPassword("test123")
            .withInitScript("init-test-db.sql");

    // Redis容器
    protected static final GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @BeforeAll
    static void startContainers() {
        mysql.start();
        redis.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // 数据库配置
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.datasource.driver-class-name", mysql::getDriverClassName);

        // Redis配置
        registry.add("spring.redis.host", redis::getHost);
        registry.add("spring.redis.port", () -> redis.getMappedPort(6379));

        // 测试环境特殊配置
        registry.add("fastweb.cache.enabled", () -> "true");
        registry.add("fastweb.security.enabled", () -> "false");
        registry.add("logging.level.com.company.fastweb", () -> "DEBUG");
    }

    /**
     * 获取测试API基础URL
     */
    protected String getBaseUrl() {
        return "http://localhost:" + port;
    }

    /**
     * 获取API URL
     */
    protected String getApiUrl(String path) {
        return getBaseUrl() + "/api" + path;
    }

    /**
     * 等待应用启动完成
     */
    protected void waitForApplicationReady() {
        try {
            Thread.sleep(2000); // 简单等待
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}