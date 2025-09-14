package com.company.fastweb.core.security.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 权限检查数据传输对象
 *
 * @author FastWeb
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionCheckDTO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 权限标识
     */
    private String permission;

    /**
     * 资源ID
     */
    private String resourceId;

    /**
     * 资源类型
     */
    private String resourceType;

    /**
     * 操作类型：read、write、delete等
     */
    private String operation;

    /**
     * 额外参数
     */
    private Map<String, Object> params;

    /**
     * 是否忽略超级管理员权限
     */
    private Boolean ignoreSuperAdmin = false;

    /**
     * 权限检查上下文
     */
    private Map<String, Object> context;
}