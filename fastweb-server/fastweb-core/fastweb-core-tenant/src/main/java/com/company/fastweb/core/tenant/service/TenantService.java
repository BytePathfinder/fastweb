package com.company.fastweb.core.tenant.service;

import com.company.fastweb.core.tenant.context.TenantContextHolder;
import com.company.fastweb.core.tenant.datasource.TenantDataSourceRouter;
import com.company.fastweb.core.tenant.util.TenantUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.function.Supplier;

/**
 * 租户服务
 * 提供租户管理的便捷方法
 *
 * @author FastWeb
 */
@Slf4j
@Service
public class TenantService {

    private final TenantDataSourceRouter dataSourceRouter;
    
    public TenantService(TenantDataSourceRouter dataSourceRouter) {
        this.dataSourceRouter = dataSourceRouter;
    }

    /**
     * 获取当前租户ID
     */
    public String getCurrentTenantId() {
        return TenantUtils.getCurrentTenantId();
    }

    /**
     * 设置当前租户ID
     */
    public void setCurrentTenantId(String tenantId) {
        if (TenantUtils.isValidTenantId(tenantId)) {
            TenantContextHolder.setTenantId(tenantId);
            dataSourceRouter.routeToTenantDataSource(tenantId);
        } else {
            throw new IllegalArgumentException("Invalid tenant id: " + tenantId);
        }
    }

    /**
     * 清除当前租户上下文
     */
    public void clearCurrentTenant() {
        TenantContextHolder.clear();
        dataSourceRouter.clearDataSourceRoute();
    }

    /**
     * 切换到指定租户
     */
    public void switchToTenant(String tenantId) {
        if (StringUtils.hasText(tenantId)) {
            setCurrentTenantId(tenantId);
        } else {
            clearCurrentTenant();
        }
    }

    /**
     * 切换到主数据源
     */
    public void switchToMaster() {
        TenantContextHolder.clear();
        dataSourceRouter.routeToMasterDataSource();
    }

    /**
     * 判断是否为默认租户
     */
    public boolean isDefaultTenant() {
        return TenantUtils.isDefaultTenant();
    }

    /**
     * 判断是否为指定租户
     */
    public boolean isTenant(String tenantId) {
        return TenantUtils.isTenant(tenantId);
    }

    /**
     * 在指定租户上下文中执行操作
     *
     * @param tenantId 租户ID
     * @param action   要执行的操作
     */
    public void executeInTenant(String tenantId, Runnable action) {
        String originalTenantId = TenantContextHolder.getTenantId();
        try {
            switchToTenant(tenantId);
            action.run();
        } finally {
            if (StringUtils.hasText(originalTenantId)) {
                switchToTenant(originalTenantId);
            } else {
                clearCurrentTenant();
            }
        }
    }

    /**
     * 在指定租户上下文中执行操作并返回结果
     *
     * @param tenantId 租户ID
     * @param supplier 要执行的操作
     * @return 操作结果
     */
    public <T> T executeInTenant(String tenantId, Supplier<T> supplier) {
        String originalTenantId = TenantContextHolder.getTenantId();
        try {
            switchToTenant(tenantId);
            return supplier.get();
        } finally {
            if (StringUtils.hasText(originalTenantId)) {
                switchToTenant(originalTenantId);
            } else {
                clearCurrentTenant();
            }
        }
    }

    /**
     * 在无租户上下文中执行操作（忽略租户过滤）
     *
     * @param action 要执行的操作
     */
    public void executeWithoutTenant(Runnable action) {
        String originalTenantId = TenantContextHolder.getTenantId();
        try {
            switchToMaster();
            action.run();
        } finally {
            if (StringUtils.hasText(originalTenantId)) {
                switchToTenant(originalTenantId);
            } else {
                clearCurrentTenant();
            }
        }
    }

    /**
     * 在无租户上下文中执行操作并返回结果（忽略租户过滤）
     *
     * @param supplier 要执行的操作
     * @return 操作结果
     */
    public <T> T executeWithoutTenant(Supplier<T> supplier) {
        String originalTenantId = TenantContextHolder.getTenantId();
        try {
            switchToMaster();
            return supplier.get();
        } finally {
            if (StringUtils.hasText(originalTenantId)) {
                switchToTenant(originalTenantId);
            } else {
                clearCurrentTenant();
            }
        }
    }
}