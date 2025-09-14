package com.company.fastweb.integration.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StopWatch;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 性能和负载测试
 * 
 * @author FastWeb
 */
public class PerformanceIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("测试API响应时间")
    void testApiResponseTime() {
        waitForApplicationReady();
        
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        
        ResponseEntity<String> response = restTemplate.getForEntity(
                getApiUrl("/doc/statistics"), 
                String.class
        );
        
        stopWatch.stop();
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        // 响应时间应该在合理范围内（例如小于1秒）
        long responseTime = stopWatch.getTotalTimeMillis();
        assertTrue(responseTime < 1000, "API响应时间过长: " + responseTime + "ms");
        
        System.out.println("API响应时间: " + responseTime + "ms");
    }

    @Test
    @DisplayName("测试并发请求处理")
    void testConcurrentRequests() throws Exception {
        waitForApplicationReady();
        
        int concurrentUsers = 10;
        int requestsPerUser = 5;
        
        ExecutorService executor = Executors.newFixedThreadPool(concurrentUsers);
        
        try {
            CompletableFuture<?>[] futures = IntStream.range(0, concurrentUsers)
                    .mapToObj(i -> CompletableFuture.runAsync(() -> {
                        for (int j = 0; j < requestsPerUser; j++) {
                            ResponseEntity<String> response = restTemplate.getForEntity(
                                    getApiUrl("/doc/groups"), 
                                    String.class
                            );
                            assertEquals(HttpStatus.OK, response.getStatusCode());
                        }
                    }, executor))
                    .toArray(CompletableFuture[]::new);
            
            // 等待所有请求完成
            CompletableFuture.allOf(futures).get();
            
            System.out.println("成功处理了 " + (concurrentUsers * requestsPerUser) + " 个并发请求");
            
        } finally {
            executor.shutdown();
        }
    }

    @Test
    @DisplayName("测试内存使用")
    void testMemoryUsage() {
        waitForApplicationReady();
        
        Runtime runtime = Runtime.getRuntime();
        
        // 获取初始内存使用情况
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();
        
        // 执行一些操作
        for (int i = 0; i < 100; i++) {
            ResponseEntity<String> response = restTemplate.getForEntity(
                    getApiUrl("/doc/apis"), 
                    String.class
            );
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }
        
        // 手动触发垃圾回收
        System.gc();
        Thread.yield();
        
        // 获取最终内存使用情况
        long finalMemory = runtime.totalMemory() - runtime.freeMemory();
        long memoryIncrease = finalMemory - initialMemory;
        
        System.out.println("初始内存使用: " + (initialMemory / 1024 / 1024) + "MB");
        System.out.println("最终内存使用: " + (finalMemory / 1024 / 1024) + "MB");
        System.out.println("内存增长: " + (memoryIncrease / 1024 / 1024) + "MB");
        
        // 内存增长应该在合理范围内
        assertTrue(memoryIncrease < 100 * 1024 * 1024, "内存增长过多: " + (memoryIncrease / 1024 / 1024) + "MB");
    }

    @Test
    @DisplayName("测试批量操作性能")
    void testBatchOperationPerformance() {
        waitForApplicationReady();
        
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        
        // 执行批量操作
        for (int i = 0; i < 50; i++) {
            ResponseEntity<String> response = restTemplate.getForEntity(
                    getApiUrl("/doc/tags"), 
                    String.class
            );
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }
        
        stopWatch.stop();
        
        long totalTime = stopWatch.getTotalTimeMillis();
        double avgTime = totalTime / 50.0;
        
        System.out.println("批量操作总时间: " + totalTime + "ms");
        System.out.println("平均每次操作时间: " + avgTime + "ms");
        
        // 平均响应时间应该合理
        assertTrue(avgTime < 200, "平均响应时间过长: " + avgTime + "ms");
    }
}