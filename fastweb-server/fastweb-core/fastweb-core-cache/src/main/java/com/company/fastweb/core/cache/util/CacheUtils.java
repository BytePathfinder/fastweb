package com.company.fastweb.core.cache.util;

import com.company.fastweb.core.cache.service.CacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 缓存工具类
 * 提供便捷的缓存操作方法
 *
 * @author FastWeb
 */
@Slf4j
@Component
public class CacheUtils {

    private static CacheService cacheService;

    @Autowired
    public void setCacheService(CacheService cacheService) {
        CacheUtils.cacheService = cacheService;
    }

    /**
     * 设置缓存
     */
    public static void set(String key, Object value) {
        cacheService.set(key, value);
    }

    /**
     * 设置缓存（带过期时间）
     */
    public static void set(String key, Object value, long timeout) {
        cacheService.set(key, value, timeout);
    }

    /**
     * 设置缓存（带过期时间和时间单位）
     */
    public static void set(String key, Object value, long timeout, TimeUnit unit) {
        long seconds = unit.toSeconds(timeout);
        cacheService.set(key, value, seconds);
    }

    /**
     * 获取缓存
     */
    public static String get(String key) {
        return cacheService.get(key);
    }

    /**
     * 获取缓存（指定类型）
     */
    public static <T> T get(String key, Class<T> clazz) {
        return cacheService.get(key, clazz);
    }

    /**
     * 获取缓存，如果不存在则执行供应商函数并缓存结果
     */
    public static <T> T getOrSet(String key, Class<T> clazz, Supplier<T> supplier) {
        T value = cacheService.get(key, clazz);
        if (value == null) {
            value = supplier.get();
            if (value != null) {
                cacheService.set(key, value);
            }
        }
        return value;
    }

    /**
     * 获取缓存，如果不存在则执行供应商函数并缓存结果（带过期时间）
     */
    public static <T> T getOrSet(String key, Class<T> clazz, Supplier<T> supplier, long timeout) {
        T value = cacheService.get(key, clazz);
        if (value == null) {
            value = supplier.get();
            if (value != null) {
                cacheService.set(key, value, timeout);
            }
        }
        return value;
    }

    /**
     * 删除缓存
     */
    public static void delete(String key) {
        cacheService.delete(key);
    }

    /**
     * 批量删除缓存
     */
    public static void delete(Collection<String> keys) {
        if (keys instanceof Set) {
            cacheService.delete((Set<String>) keys);
        } else {
            keys.forEach(cacheService::delete);
        }
    }

    /**
     * 检查缓存是否存在
     */
    public static boolean exists(String key) {
        return cacheService.exists(key);
    }

    /**
     * 设置过期时间
     */
    public static void expire(String key, long timeout) {
        cacheService.expire(key, timeout);
    }

    /**
     * 设置过期时间（带时间单位）
     */
    public static void expire(String key, long timeout, TimeUnit unit) {
        long seconds = unit.toSeconds(timeout);
        cacheService.expire(key, seconds);
    }

    /**
     * 获取剩余过期时间
     */
    public static long getExpire(String key) {
        return cacheService.getExpire(key);
    }

    /**
     * 根据模式获取键集合
     */
    public static Set<String> keys(String pattern) {
        return cacheService.keys(pattern);
    }

    /**
     * 清空指定缓存区域
     */
    public static void clear(String cacheName) {
        cacheService.clear(cacheName);
    }

    /**
     * 删除匹配模式的所有缓存
     */
    public static void deleteByPattern(String pattern) {
        Set<String> keys = cacheService.keys(pattern);
        if (!keys.isEmpty()) {
            cacheService.delete(keys);
        }
    }

    /**
     * 获取缓存大小
     */
    public static long size() {
        return cacheService.size();
    }

    /**
     * 获取匹配模式的缓存数量
     */
    public static long size(String pattern) {
        return cacheService.size(pattern);
    }

    /**
     * 缓存命名空间工具
     */
    public static class Namespace {
        /**
         * 生成带命名空间的键
         */
        public static String key(String namespace, String key) {
            return namespace + ":" + key;
        }

        /**
         * 生成带命名空间和模块的键
         */
        public static String key(String namespace, String module, String key) {
            return namespace + ":" + module + ":" + key;
        }

        /**
         * 生成用户相关的键
         */
        public static String userKey(String userId, String key) {
            return key("user", userId, key);
        }

        /**
         * 生成系统配置键
         */
        public static String configKey(String key) {
            return key("config", key);
        }

        /**
         * 生成会话键
         */
        public static String sessionKey(String sessionId, String key) {
            return key("session", sessionId, key);
        }

        /**
         * 生成缓存模式（用于批量操作）
         */
        public static String pattern(String namespace) {
            return namespace + ":*";
        }

        /**
         * 生成模块模式
         */
        public static String pattern(String namespace, String module) {
            return namespace + ":" + module + ":*";
        }
    }

    /**
     * 缓存时间常量
     */
    public static class Timeout {
        /** 1分钟 */
        public static final long ONE_MINUTE = 60;
        /** 5分钟 */
        public static final long FIVE_MINUTES = 300;
        /** 10分钟 */
        public static final long TEN_MINUTES = 600;
        /** 30分钟 */
        public static final long THIRTY_MINUTES = 1800;
        /** 1小时 */
        public static final long ONE_HOUR = 3600;
        /** 2小时 */
        public static final long TWO_HOURS = 7200;
        /** 6小时 */
        public static final long SIX_HOURS = 21600;
        /** 12小时 */
        public static final long TWELVE_HOURS = 43200;
        /** 1天 */
        public static final long ONE_DAY = 86400;
        /** 1周 */
        public static final long ONE_WEEK = 604800;
        /** 1个月 */
        public static final long ONE_MONTH = 2592000;
    }
}