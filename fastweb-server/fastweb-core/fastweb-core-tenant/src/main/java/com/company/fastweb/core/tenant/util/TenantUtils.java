package com.company.fastweb.core.tenant.util;

import com.company.fastweb.core.tenant.context.TenantContextHolder;
import org.springframework.util.StringUtils;

import java.util.function.Supplier;

/**
 * 租户工具类
 * 提供便捷的租户操作方法
 *
 * @author FastWeb
 */
public class TenantUtils {

    /**
     * 默认租户ID
     */
    public static final String DEFAULT_TENANT_ID = "000000";

    /**
     * 获取当前租户ID
     * 如果未设置，返回默认租户ID
     */
    public static String getCurrentTenantId() {
        String tenantId = TenantContextHolder.getTenantId();
        return StringUtils.hasText(tenantId) ? tenantId : DEFAULT_TENANT_ID;
    }

    /**
     * 获取当前租户ID
     * 如果未设置，返回null
     */
    public static String getCurrentTenantIdOrNull() {
        return TenantContextHolder.getTenantId();
    }

    /**
     * 判断是否为默认租户
     */
    public static boolean isDefaultTenant() {
        String tenantId = TenantContextHolder.getTenantId();
        return !StringUtils.hasText(tenantId) || DEFAULT_TENANT_ID.equals(tenantId);
    }

    /**
     * 判断是否为指定租户
     */
    public static boolean isTenant(String tenantId) {
        String currentTenantId = TenantContextHolder.getTenantId();
        return tenantId != null && tenantId.equals(currentTenantId);
    }

    /**
     * 在指定租户上下文中执行操作
     *
     * @param tenantId 租户ID
     * @param action   要执行的操作
     */
    public static void executeInTenant(String tenantId, Runnable action) {
        String originalTenantId = TenantContextHolder.getTenantId();
        try {
            TenantContextHolder.setTenantId(tenantId);
            action.run();
        } finally {
            TenantContextHolder.setTenantId(originalTenantId);
        }
    }

    /**
     * 在指定租户上下文中执行操作并返回结果
     *
     * @param tenantId 租户ID
     * @param supplier 要执行的操作
     * @return 操作结果
     */
    public static <T> T executeInTenant(String tenantId, Supplier<T> supplier) {
        String originalTenantId = TenantContextHolder.getTenantId();
        try {
            TenantContextHolder.setTenantId(tenantId);
            return supplier.get();
        } finally {
            TenantContextHolder.setTenantId(originalTenantId);
        }
    }

    /**
     * 在无租户上下文中执行操作（忽略租户过滤）
     *
     * @param action 要执行的操作
     */
    public static void executeWithoutTenant(Runnable action) {
        String originalTenantId = TenantContextHolder.getTenantId();
        try {
            TenantContextHolder.clear();
            action.run();
        } finally {
            TenantContextHolder.setTenantId(originalTenantId);
        }
    }

    /**
     * 在无租户上下文中执行操作并返回结果（忽略租户过滤）
     *
     * @param supplier 要执行的操作
     * @return 操作结果
     */
    public static <T> T executeWithoutTenant(Supplier<T> supplier) {
        String originalTenantId = TenantContextHolder.getTenantId();
        try {
            TenantContextHolder.clear();
            return supplier.get();
        } finally {
            TenantContextHolder.setTenantId(originalTenantId);
        }
    }

    /**
     * 生成租户感知的缓存键
     *
     * @param key 原始键
     * @return 带租户前缀的键
     */
    public static String buildTenantCacheKey(String key) {
        String tenantId = getCurrentTenantId();
        return "tenant_" + tenantId + ":" + key;
    }

    /**
     * 生成租户数据源名称
     *
     * @param tenantId 租户ID
     * @return 数据源名称
     */
    public static String buildTenantDataSourceName(String tenantId) {
        return "tenant_" + tenantId;
    }

    /**
     * 验证租户ID格式
     *
     * @param tenantId 租户ID
     * @return 是否有效
     */
    public static boolean isValidTenantId(String tenantId) {
        return StringUtils.hasText(tenantId) && tenantId.matches("^[0-9]{6}$");
    }
}