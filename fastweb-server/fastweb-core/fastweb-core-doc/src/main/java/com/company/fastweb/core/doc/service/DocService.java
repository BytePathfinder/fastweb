package com.company.fastweb.core.doc.service;

import com.company.fastweb.core.doc.model.ApiDocInfo;

import java.util.List;
import java.util.Map;

/**
 * API文档服务接口
 *
 * @author FastWeb
 */
public interface DocService {

    /**
     * 获取所有API文档信息
     *
     * @return API文档信息列表
     */
    List<ApiDocInfo> getAllApiDocs();

    /**
     * 根据分组获取API文档
     *
     * @param group 分组名称
     * @return API文档信息列表
     */
    List<ApiDocInfo> getApiDocsByGroup(String group);

    /**
     * 根据标签获取API文档
     *
     * @param tag 标签名称
     * @return API文档信息列表
     */
    List<ApiDocInfo> getApiDocsByTag(String tag);

    /**
     * 搜索API文档
     *
     * @param keyword 关键词
     * @return API文档信息列表
     */
    List<ApiDocInfo> searchApiDocs(String keyword);

    /**
     * 获取API统计信息
     *
     * @return 统计信息
     */
    Map<String, Object> getApiStatistics();

    /**
     * 导出API文档
     *
     * @param format 导出格式（json, yaml, html）
     * @param group 分组（可选）
     * @return 导出文件路径
     */
    String exportApiDocs(String format, String group);

    /**
     * 生成API变更日志
     *
     * @param fromVersion 起始版本
     * @param toVersion 目标版本
     * @return 变更日志
     */
    String generateChangeLog(String fromVersion, String toVersion);

    /**
     * 验证API文档完整性
     *
     * @return 验证结果
     */
    Map<String, Object> validateApiDocs();

    /**
     * 获取分组信息
     *
     * @return 分组信息列表
     */
    List<Map<String, Object>> getGroups();

    /**
     * 获取标签信息
     *
     * @return 标签信息列表
     */
    List<Map<String, Object>> getTags();

    /**
     * 刷新文档缓存
     */
    void refreshCache();
}