package com.company.fastweb.core.audit.model;

/**
 * 操作类型枚举
 *
 * @author FastWeb
 */
public enum OperationType {

    /**
     * 查询操作
     */
    SELECT("SELECT", "查询"),

    /**
     * 新增操作
     */
    INSERT("INSERT", "新增"),

    /**
     * 更新操作
     */
    UPDATE("UPDATE", "更新"),

    /**
     * 删除操作
     */
    DELETE("DELETE", "删除"),

    /**
     * 登录操作
     */
    LOGIN("LOGIN", "登录"),

    /**
     * 登出操作
     */
    LOGOUT("LOGOUT", "登出"),

    /**
     * 导入操作
     */
    IMPORT("IMPORT", "导入"),

    /**
     * 导出操作
     */
    EXPORT("EXPORT", "导出"),

    /**
     * 下载操作
     */
    DOWNLOAD("DOWNLOAD", "下载"),

    /**
     * 上传操作
     */
    UPLOAD("UPLOAD", "上传"),

    /**
     * 审批操作
     */
    APPROVE("APPROVE", "审批"),

    /**
     * 配置操作
     */
    CONFIG("CONFIG", "配置"),

    /**
     * 其他操作
     */
    OTHER("OTHER", "其他");

    private final String code;
    private final String description;

    OperationType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据代码获取操作类型
     */
    public static OperationType fromCode(String code) {
        for (OperationType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return OTHER;
    }
}