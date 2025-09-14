package com.company.fastweb.core.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 配置工具类
 *
 * @author FastWeb
 */
@Slf4j
public class ConfigUtils {

    /**
     * 环境变量
     */
    private static Environment environment;

    /**
     * 配置缓存
     */
    private static final Map<String, Object> CONFIG_CACHE = new ConcurrentHashMap<>();

    /**
     * 设置环境变量
     */
    public static void setEnvironment(Environment env) {
        environment = env;
    }

    /**
     * 获取字符串配置
     */
    public static String getString(String key) {
        return getString(key, null);
    }

    /**
     * 获取字符串配置
     */
    public static String getString(String key, String defaultValue) {
        if (environment == null) {
            log.warn("Environment not initialized, returning default value for key: {}", key);
            return defaultValue;
        }
        return environment.getProperty(key, defaultValue);
    }

    /**
     * 获取整数配置
     */
    public static Integer getInt(String key) {
        return getInt(key, null);
    }

    /**
     * 获取整数配置
     */
    public static Integer getInt(String key, Integer defaultValue) {
        if (environment == null) {
            log.warn("Environment not initialized, returning default value for key: {}", key);
            return defaultValue;
        }
        return environment.getProperty(key, Integer.class, defaultValue);
    }

    /**
     * 获取长整数配置
     */
    public static Long getLong(String key) {
        return getLong(key, null);
    }

    /**
     * 获取长整数配置
     */
    public static Long getLong(String key, Long defaultValue) {
        if (environment == null) {
            log.warn("Environment not initialized, returning default value for key: {}", key);
            return defaultValue;
        }
        return environment.getProperty(key, Long.class, defaultValue);
    }

    /**
     * 获取布尔配置
     */
    public static Boolean getBoolean(String key) {
        return getBoolean(key, null);
    }

    /**
     * 获取布尔配置
     */
    public static Boolean getBoolean(String key, Boolean defaultValue) {
        if (environment == null) {
            log.warn("Environment not initialized, returning default value for key: {}", key);
            return defaultValue;
        }
        return environment.getProperty(key, Boolean.class, defaultValue);
    }

    /**
     * 获取浮点数配置
     */
    public static Double getDouble(String key) {
        return getDouble(key, null);
    }

    /**
     * 获取浮点数配置
     */
    public static Double getDouble(String key, Double defaultValue) {
        if (environment == null) {
            log.warn("Environment not initialized, returning default value for key: {}", key);
            return defaultValue;
        }
        return environment.getProperty(key, Double.class, defaultValue);
    }

    /**
     * 获取配置对象（支持类型转换）
     */
    @SuppressWarnings("unchecked")
    public static <T> T getConfigObject(String key, Class<T> clazz) {
        if (environment == null) {
            log.warn("Environment not initialized, returning null for key: {}", key);
            return null;
        }

        // 尝试从缓存获取
        String cacheKey = key + ":" + clazz.getName();
        Object cached = CONFIG_CACHE.get(cacheKey);
        if (cached != null) {
            return (T) cached;
        }

        try {
            T value = environment.getProperty(key, clazz);
            if (value != null) {
                CONFIG_CACHE.put(cacheKey, value);
            }
            return value;
        } catch (Exception e) {
            log.error("Failed to get config object for key: {}, class: {}", key, clazz.getName(), e);
            return null;
        }
    }

    /**
     * 获取数组配置
     */
    public static String[] getStringArray(String key) {
        return getStringArray(key, ",");
    }

    /**
     * 获取数组配置
     */
    public static String[] getStringArray(String key, String separator) {
        String value = getString(key);
        if (StringUtils.isBlank(value)) {
            return new String[0];
        }
        return Arrays.stream(value.split(separator))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .toArray(String[]::new);
    }

    /**
     * 判断是否存在配置
     */
    public static boolean containsProperty(String key) {
        return environment != null && environment.containsProperty(key);
    }

    /**
     * 获取激活的配置文件
     */
    public static String[] getActiveProfiles() {
        return environment != null ? environment.getActiveProfiles() : new String[0];
    }

    /**
     * 判断是否为开发环境
     */
    public static boolean isDev() {
        return hasProfile("dev");
    }

    /**
     * 判断是否为测试环境
     */
    public static boolean isTest() {
        return hasProfile("test");
    }

    /**
     * 判断是否为生产环境
     */
    public static boolean isProd() {
        return hasProfile("prod");
    }

    /**
     * 判断是否包含指定的profile
     */
    public static boolean hasProfile(String profile) {
        if (environment == null) {
            return false;
        }
        String[] activeProfiles = environment.getActiveProfiles();
        return Arrays.asList(activeProfiles).contains(profile);
    }

    /**
     * 清除配置缓存
     */
    public static void clearCache() {
        CONFIG_CACHE.clear();
    }

    /**
     * 清除指定配置缓存
     */
    public static void clearCache(String key) {
        CONFIG_CACHE.entrySet().removeIf(entry -> entry.getKey().startsWith(key));
    }
}