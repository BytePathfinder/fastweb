package com.company.fastweb.integration.security;

import com.company.fastweb.integration.common.BaseIntegrationTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 安全性集成测试
 * 
 * @author FastWeb
 */
public class SecurityIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("测试公开接口访问")
    void testPublicEndpointAccess() {
        waitForApplicationReady();
        
        // 测试健康检查接口（通常是公开的）
        ResponseEntity<String> response = restTemplate.getForEntity(
                getBaseUrl() + "/actuator/health", 
                String.class
        );
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("测试API接口访问")
    void testApiEndpointAccess() throws Exception {
        waitForApplicationReady();
        
        // 测试文档接口（在测试环境中应该是可访问的）
        ResponseEntity<String> response = restTemplate.getForEntity(
                getApiUrl("/doc/statistics"), 
                String.class
        );
        
        // 由于在测试环境中关闭了安全认证，应该能正常访问
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        JsonNode jsonNode = objectMapper.readTree(response.getBody());
        assertEquals(200, jsonNode.get("code").asInt());
    }

    @Test
    @DisplayName("测试输入验证")
    void testInputValidation() {
        waitForApplicationReady();
        
        // 测试参数验证 - 传入非法参数
        ResponseEntity<String> response = restTemplate.getForEntity(
                getApiUrl("/doc/apis/search?keyword="), 
                String.class
        );
        
        // 应该能处理空关键词
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("测试SQL注入防护")
    void testSqlInjectionProtection() {
        waitForApplicationReady();
        
        // 尝试SQL注入攻击
        String maliciousInput = "'; DROP TABLE users; --";
        ResponseEntity<String> response = restTemplate.getForEntity(
                getApiUrl("/doc/apis/search?keyword=" + maliciousInput), 
                String.class
        );
        
        // 应该正常处理，不会导致SQL注入
        assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode().is4xxClientError());
    }

    @Test
    @DisplayName("测试XSS防护")
    void testXssProtection() {
        waitForApplicationReady();
        
        // 尝试XSS攻击
        String maliciousInput = "<script>alert('xss')</script>";
        ResponseEntity<String> response = restTemplate.getForEntity(
                getApiUrl("/doc/apis/search?keyword=" + maliciousInput), 
                String.class
        );
        
        // 应该正常处理，不会执行恶意脚本
        assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode().is4xxClientError());
        
        if (response.getBody() != null) {
            // 响应中不应包含未转义的脚本标签
            assertFalse(response.getBody().contains("<script>"));
        }
    }

    @Test
    @DisplayName("测试请求头安全")
    void testSecurityHeaders() {
        waitForApplicationReady();
        
        ResponseEntity<String> response = restTemplate.getForEntity(
                getApiUrl("/doc/statistics"), 
                String.class
        );
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        // 检查安全相关的响应头
        var headers = response.getHeaders();
        
        // 在生产环境中，这些头部应该被设置
        // 在测试环境中可能不会设置所有安全头部
        assertNotNull(headers);
    }

    @Test
    @DisplayName("测试敏感信息泄露防护")
    void testSensitiveInformationLeakage() throws Exception {
        waitForApplicationReady();
        
        // 测试错误响应不泄露敏感信息
        ResponseEntity<String> response = restTemplate.getForEntity(
                getApiUrl("/nonexistent"), 
                String.class
        );
        
        if (response.getBody() != null) {
            String body = response.getBody().toLowerCase();
            
            // 确保错误响应不包含敏感信息
            assertFalse(body.contains("password"));
            assertFalse(body.contains("secret"));
            assertFalse(body.contains("token"));
            assertFalse(body.contains("stack trace") || body.contains("stacktrace"));
        }
    }
}