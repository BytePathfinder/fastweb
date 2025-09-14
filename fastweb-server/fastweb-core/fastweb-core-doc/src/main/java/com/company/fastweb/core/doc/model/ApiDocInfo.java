package com.company.fastweb.core.doc.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * API文档信息模型
 *
 * @author FastWeb
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiDocInfo {

    /**
     * API路径
     */
    private String path;

    /**
     * HTTP方法
     */
    private String method;

    /**
     * API名称
     */
    private String name;

    /**
     * API描述
     */
    private String description;

    /**
     * 所属分组
     */
    private String group;

    /**
     * 标签列表
     */
    private List<String> tags;

    /**
     * 参数信息
     */
    private List<ParameterInfo> parameters;

    /**
     * 响应信息
     */
    private Map<String, ResponseInfo> responses;

    /**
     * 是否需要认证
     */
    private boolean requireAuth;

    /**
     * 权限要求
     */
    private List<String> permissions;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 参数信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParameterInfo {
        /**
         * 参数名称
         */
        private String name;

        /**
         * 参数类型
         */
        private String type;

        /**
         * 参数位置
         */
        private String in;

        /**
         * 是否必填
         */
        private boolean required;

        /**
         * 参数描述
         */
        private String description;

        /**
         * 默认值
         */
        private String defaultValue;

        /**
         * 示例值
         */
        private String example;
    }

    /**
     * 响应信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResponseInfo {
        /**
         * 状态码
         */
        private String statusCode;

        /**
         * 响应描述
         */
        private String description;

        /**
         * 响应类型
         */
        private String contentType;

        /**
         * 响应结构
         */
        private String schema;

        /**
         * 响应示例
         */
        private String example;
    }
}