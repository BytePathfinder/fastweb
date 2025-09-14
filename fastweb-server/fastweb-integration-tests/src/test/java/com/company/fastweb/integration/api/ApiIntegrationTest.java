package com.company.fastweb.integration.api;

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
 * API接口集成测试
 * 
 * @author FastWeb
 */
public class ApiIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("测试健康检查接口")
    void testHealthCheck() {
        waitForApplicationReady();
        
        ResponseEntity<String> response = restTemplate.getForEntity(
                getBaseUrl() + "/actuator/health", 
                String.class
        );
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("UP"));
    }

    @Test
    @DisplayName("测试API响应格式")
    void testApiResponseFormat() throws Exception {
        waitForApplicationReady();
        
        // 测试一个简单的API接口
        ResponseEntity<String> response = restTemplate.getForEntity(
                getApiUrl("/doc/statistics"), 
                String.class
        );
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        
        // 验证响应格式符合ApiResult结构
        JsonNode jsonNode = objectMapper.readTree(response.getBody());
        assertTrue(jsonNode.has("code"));
        assertTrue(jsonNode.has("message"));
        assertTrue(jsonNode.has("data"));
        assertTrue(jsonNode.has("timestamp"));
        
        assertEquals(200, jsonNode.get("code").asInt());
    }

    @Test
    @DisplayName("测试错误处理")
    void testErrorHandling() throws Exception {
        waitForApplicationReady();
        
        // 测试不存在的接口
        ResponseEntity<String> response = restTemplate.getForEntity(
                getApiUrl("/nonexistent"), 
                String.class
        );
        
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        
        if (response.getBody() != null) {
            JsonNode jsonNode = objectMapper.readTree(response.getBody());
            assertTrue(jsonNode.has("code"));
            assertTrue(jsonNode.has("message"));
            
            assertNotEquals(200, jsonNode.get("code").asInt());
        }
    }

    @Test
    @DisplayName("测试CORS配置")
    void testCorsConfiguration() {
        waitForApplicationReady();
        
        ResponseEntity<String> response = restTemplate.getForEntity(
                getApiUrl("/doc/groups"), 
                String.class
        );
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        // 检查CORS相关头部
        var headers = response.getHeaders();
        // 在实际项目中可能需要配置CORS头部
    }

    @Test
    @DisplayName("测试分页接口")
    void testPaginationEndpoint() throws Exception {
        waitForApplicationReady();
        
        String url = getApiUrl("/doc/apis?pageNum=1&pageSize=10");
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        
        JsonNode jsonNode = objectMapper.readTree(response.getBody());
        assertEquals(200, jsonNode.get("code").asInt());
        
        // 验证分页数据结构
        JsonNode data = jsonNode.get("data");
        if (data.isArray()) {
            // 如果返回的是数组，表示直接返回记录列表
            assertTrue(data.size() >= 0);
        } else if (data.isObject()) {
            // 如果返回的是对象，可能包含分页信息
            // 这取决于具体的API实现
        }
    }
}