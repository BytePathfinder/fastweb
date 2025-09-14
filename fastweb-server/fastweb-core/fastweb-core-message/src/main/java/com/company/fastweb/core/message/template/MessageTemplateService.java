package com.company.fastweb.core.message.template;

import java.util.Map;

/**
 * 消息模板服务接口
 *
 * @author FastWeb
 */
public interface MessageTemplateService {

    /**
     * 渲染模板
     *
     * @param template 模板内容
     * @param params 参数
     * @return 渲染后的内容
     */
    String renderTemplate(String template, Map<String, Object> params);

    /**
     * 获取模板内容
     *
     * @param templateName 模板名称
     * @return 模板内容
     */
    String getTemplate(String templateName);

    /**
     * 保存模板
     *
     * @param templateName 模板名称
     * @param content 模板内容
     */
    void saveTemplate(String templateName, String content);

    /**
     * 删除模板
     *
     * @param templateName 模板名称
     */
    void deleteTemplate(String templateName);

    /**
     * 检查模板是否存在
     *
     * @param templateName 模板名称
     * @return 是否存在
     */
    boolean templateExists(String templateName);
}