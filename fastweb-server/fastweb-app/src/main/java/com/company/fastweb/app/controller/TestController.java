package com.company.fastweb.app.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 *
 * @author FastWeb
 */
@Slf4j
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("timestamp", LocalDateTime.now());
        data.put("application", "FastWeb");
        data.put("version", "1.0.0");
        
        log.info("健康检查请求");
        return ResponseEntity.ok(data);
    }

    /**
     * 测试公开接口
     */
    @GetMapping("/public")
    public ResponseEntity<Map<String, String>> publicEndpoint() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "公开接口访问成功");
        return ResponseEntity.ok(response);
    }

    /**
     * 测试异常处理
     */
    @GetMapping("/error")
    public ResponseEntity<String> testError() {
        throw new RuntimeException("这是一个测试异常");
    }

    /**
     * 测试业务异常
     */
    @GetMapping("/biz-error")
    public ResponseEntity<String> testBizError() {
        throw new com.company.fastweb.core.exception.BizException("这是一个业务异常");
    }

    /**
     * 获取系统信息
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getSystemInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("java.version", System.getProperty("java.version"));
        info.put("os.name", System.getProperty("os.name"));
        info.put("user.timezone", System.getProperty("user.timezone"));
        info.put("file.encoding", System.getProperty("file.encoding"));
        info.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(info);
    }
}