package com.company.fastweb.biz.system.service;

import com.company.fastweb.biz.system.entity.SysConfig;
import com.company.fastweb.core.common.model.PageQuery;
import com.company.fastweb.core.common.model.PageResult;

import java.util.List;

/**
 * 系统配置服务接口
 *
 * @author FastWeb
 */
public interface SysConfigService {

    /**
     * 分页查询系统配置
     *
     * @param pageQuery 分页参数
     * @param configName 配置名称
     * @param configKey 配置键名
     * @param configType 配置类型
     * @return 分页结果
     */
    PageResult<SysConfig> getConfigPage(PageQuery pageQuery, String configName, String configKey, String configType);

    /**
     * 根据ID获取配置
     *
     * @param configId 配置ID
     * @return 系统配置
     */
    SysConfig getConfigById(Long configId);

    /**
     * 根据配置键名获取配置值
     *
     * @param configKey 配置键名
     * @return 配置值
     */
    String getConfigValueByKey(String configKey);

    /**
     * 创建系统配置
     *
     * @param sysConfig 系统配置
     * @return 创建结果
     */
    boolean createConfig(SysConfig sysConfig);

    /**
     * 更新系统配置
     *
     * @param sysConfig 系统配置
     * @return 更新结果
     */
    boolean updateConfig(SysConfig sysConfig);

    /**
     * 删除系统配置
     *
     * @param configIds 配置ID列表
     * @return 删除结果
     */
    boolean deleteConfigs(List<Long> configIds);

    /**
     * 检查配置键名是否存在
     *
     * @param configKey 配置键名
     * @param configId 配置ID（更新时排除自己）
     * @return 是否存在
     */
    boolean isConfigKeyExists(String configKey, Long configId);

    /**
     * 刷新配置缓存
     */
    void refreshConfigCache();

    /**
     * 获取所有配置类型
     *
     * @return 配置类型列表
     */
    List<String> getConfigTypes();
}