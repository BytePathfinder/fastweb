package com.company.fastweb.integration.cache;

import com.company.fastweb.integration.common.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 缓存系统集成测试
 * 
 * @author FastWeb
 */
public class CacheIntegrationTest extends BaseIntegrationTest {

    @Autowired(required = false)
    private StringRedisTemplate stringRedisTemplate;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    @Test
    @DisplayName("测试Redis连接")
    void testRedisConnection() {
        if (stringRedisTemplate != null) {
            // 测试Redis连接
            String testKey = "test:connection";
            String testValue = "hello";
            
            stringRedisTemplate.opsForValue().set(testKey, testValue);
            String result = stringRedisTemplate.opsForValue().get(testKey);
            
            assertEquals(testValue, result);
            
            // 清理测试数据
            stringRedisTemplate.delete(testKey);
        }
    }

    @Test
    @DisplayName("测试缓存过期")
    void testCacheExpiration() {
        if (stringRedisTemplate != null) {
            String testKey = "test:expiration";
            String testValue = "expire-me";
            
            // 设置1秒过期
            stringRedisTemplate.opsForValue().set(testKey, testValue, Duration.ofSeconds(1));
            
            // 立即检查值存在
            assertEquals(testValue, stringRedisTemplate.opsForValue().get(testKey));
            
            // 等待过期
            await().atMost(Duration.ofSeconds(2))
                    .until(() -> stringRedisTemplate.opsForValue().get(testKey) == null);
        }
    }

    @Test
    @DisplayName("测试缓存操作")
    void testCacheOperations() {
        if (redisTemplate != null) {
            String hashKey = "test:hash";
            
            // 测试Hash操作
            redisTemplate.opsForHash().put(hashKey, "field1", "value1");
            redisTemplate.opsForHash().put(hashKey, "field2", "value2");
            
            assertEquals("value1", redisTemplate.opsForHash().get(hashKey, "field1"));
            assertEquals("value2", redisTemplate.opsForHash().get(hashKey, "field2"));
            
            // 测试List操作
            String listKey = "test:list";
            redisTemplate.opsForList().rightPush(listKey, "item1");
            redisTemplate.opsForList().rightPush(listKey, "item2");
            
            assertEquals(2L, redisTemplate.opsForList().size(listKey));
            assertEquals("item1", redisTemplate.opsForList().index(listKey, 0));
            
            // 清理测试数据
            redisTemplate.delete(hashKey);
            redisTemplate.delete(listKey);
        }
    }

    @Test
    @DisplayName("测试缓存命名空间")
    void testCacheNamespace() {
        if (stringRedisTemplate != null) {
            String namespace1 = "ns1:test:key";
            String namespace2 = "ns2:test:key";
            
            stringRedisTemplate.opsForValue().set(namespace1, "value1");
            stringRedisTemplate.opsForValue().set(namespace2, "value2");
            
            assertEquals("value1", stringRedisTemplate.opsForValue().get(namespace1));
            assertEquals("value2", stringRedisTemplate.opsForValue().get(namespace2));
            
            // 清理
            stringRedisTemplate.delete(namespace1);
            stringRedisTemplate.delete(namespace2);
        }
    }

    @Test
    @DisplayName("测试批量操作")
    void testBatchOperations() {
        if (stringRedisTemplate != null) {
            String keyPrefix = "test:batch:";
            
            // 批量设置
            for (int i = 0; i < 10; i++) {
                stringRedisTemplate.opsForValue().set(keyPrefix + i, "value" + i);
            }
            
            // 批量获取
            for (int i = 0; i < 10; i++) {
                String value = stringRedisTemplate.opsForValue().get(keyPrefix + i);
                assertEquals("value" + i, value);
            }
            
            // 批量删除
            for (int i = 0; i < 10; i++) {
                stringRedisTemplate.delete(keyPrefix + i);
            }
        }
    }
}