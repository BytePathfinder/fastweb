package com.company.fastweb.biz.system.service.impl;

import com.company.fastweb.biz.system.entity.SysConfig;
import com.company.fastweb.biz.system.service.SysConfigService;
import com.company.fastweb.core.common.model.PageQuery;
import com.company.fastweb.core.common.model.PageResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 系统配置服务实现类
 *
 * @author FastWeb
 */
@Service
public class SysConfigServiceImpl implements SysConfigService {

    // 模拟配置缓存
    private final Map<String, String> configCache = new ConcurrentHashMap<>();

    @Override
    public PageResult<SysConfig> getConfigPage(PageQuery pageQuery, String configName, String configKey, String configType) {
        // 模拟分页查询
        List<SysConfig> configs = new ArrayList<>();
        return PageResult.<SysConfig>builder()
                .records(configs)
                .total(0L)
                .size((long) pageQuery.getPageSize())
                .current((long) pageQuery.getPageNum())
                .pages(0L)
                .build();
    }

    @Override
    public SysConfig getConfigById(Long configId) {
        // 模拟根据ID查询
        return new SysConfig();
    }

    @Override
    public String getConfigValueByKey(String configKey) {
        return configCache.get(configKey);
    }

    @Override
    public boolean createConfig(SysConfig sysConfig) {
        // 模拟创建配置
        if (sysConfig.getConfigKey() != null && sysConfig.getConfigValue() != null) {
            configCache.put(sysConfig.getConfigKey(), sysConfig.getConfigValue());
        }
        return true;
    }

    @Override
    public boolean updateConfig(SysConfig sysConfig) {
        // 模拟更新配置
        if (sysConfig.getConfigKey() != null && sysConfig.getConfigValue() != null) {
            configCache.put(sysConfig.getConfigKey(), sysConfig.getConfigValue());
        }
        return true;
    }

    @Override
    public boolean deleteConfigs(List<Long> configIds) {
        // 模拟删除配置
        return true;
    }

    @Override
    public boolean isConfigKeyExists(String configKey, Long configId) {
        return configCache.containsKey(configKey);
    }

    @Override
    public void refreshConfigCache() {
        configCache.clear();
        System.out.println("系统配置缓存已刷新");
    }

    @Override
    public List<String> getConfigTypes() {
        return List.of("系统配置", "业务配置", "安全配置", "缓存配置");
    }
}