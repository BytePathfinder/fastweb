-- FastWeb数据库初始化脚本

-- 设置字符集
SET NAMES utf8mb4;

-- 创建系统配置表
CREATE TABLE IF NOT EXISTS `sys_config` (
    `config_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `config_name` VARCHAR(100) NOT NULL COMMENT '配置名称',
    `config_key` VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键名',
    `config_value` TEXT COMMENT '配置键值',
    `config_type` VARCHAR(50) DEFAULT 'system' COMMENT '配置类型',
    `is_system` BOOLEAN DEFAULT FALSE COMMENT '是否系统内置',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_by` VARCHAR(50) COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(50) COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` BOOLEAN DEFAULT FALSE COMMENT '删除标志',
    INDEX `idx_config_key` (`config_key`),
    INDEX `idx_config_type` (`config_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 创建用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
    `user_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `avatar` VARCHAR(255) COMMENT '头像',
    `status` VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
    `create_by` VARCHAR(50) COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(50) COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` BOOLEAN DEFAULT FALSE COMMENT '删除标志',
    INDEX `idx_username` (`username`),
    INDEX `idx_email` (`email`),
    INDEX `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创建角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
    `role_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_code` VARCHAR(50) NOT NULL UNIQUE COMMENT '角色代码',
    `role_desc` VARCHAR(200) COMMENT '角色描述',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    `create_by` VARCHAR(50) COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(50) COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` BOOLEAN DEFAULT FALSE COMMENT '删除标志',
    INDEX `idx_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 创建权限表
CREATE TABLE IF NOT EXISTS `sys_permission` (
    `permission_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `permission_name` VARCHAR(100) NOT NULL COMMENT '权限名称',
    `permission_code` VARCHAR(100) NOT NULL UNIQUE COMMENT '权限代码',
    `resource_type` VARCHAR(20) COMMENT '资源类型',
    `resource_path` VARCHAR(200) COMMENT '资源路径',
    `permission_desc` VARCHAR(200) COMMENT '权限描述',
    `status` VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` BOOLEAN DEFAULT FALSE COMMENT '删除标志',
    INDEX `idx_permission_code` (`permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 创建用户角色关联表
CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 创建角色权限关联表
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    INDEX `idx_role_id` (`role_id`),
    INDEX `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 创建审计日志表
CREATE TABLE IF NOT EXISTS `audit_log` (
    `log_id` VARCHAR(50) PRIMARY KEY,
    `operation_type` VARCHAR(20) NOT NULL COMMENT '操作类型',
    `module` VARCHAR(50) COMMENT '模块',
    `function` VARCHAR(100) COMMENT '功能',
    `description` VARCHAR(200) COMMENT '描述',
    `result` VARCHAR(20) COMMENT '操作结果',
    `user_id` VARCHAR(50) COMMENT '用户ID',
    `username` VARCHAR(50) COMMENT '用户名',
    `client_ip` VARCHAR(50) COMMENT '客户端IP',
    `user_agent` VARCHAR(500) COMMENT '用户代理',
    `request_uri` VARCHAR(200) COMMENT '请求URI',
    `request_method` VARCHAR(10) COMMENT '请求方法',
    `request_params` TEXT COMMENT '请求参数',
    `response_data` TEXT COMMENT '响应数据',
    `before_data` TEXT COMMENT '变更前数据',
    `after_data` TEXT COMMENT '变更后数据',
    `changed_fields` VARCHAR(500) COMMENT '变更字段',
    `operation_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    `duration` BIGINT COMMENT '执行时长(ms)',
    `error_message` VARCHAR(1000) COMMENT '错误信息',
    INDEX `idx_operation_type` (`operation_type`),
    INDEX `idx_module` (`module`),
    INDEX `idx_username` (`username`),
    INDEX `idx_operation_time` (`operation_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审计日志表';

-- 插入初始配置数据
INSERT INTO `sys_config` (`config_name`, `config_key`, `config_value`, `config_type`, `is_system`, `create_by`) VALUES
('系统名称', 'system.name', 'FastWeb管理系统', 'system', TRUE, 'system'),
('系统版本', 'system.version', '1.0.0', 'system', TRUE, 'system'),
('系统描述', 'system.description', 'FastWeb企业级Web开发框架', 'system', TRUE, 'system'),
('登录验证码', 'login.captcha.enabled', 'true', 'security', FALSE, 'system'),
('密码复杂度', 'password.complexity', 'medium', 'security', FALSE, 'system'),
('会话超时时间', 'session.timeout', '7200', 'security', FALSE, 'system'),
('文件上传大小', 'upload.max.size', '10485760', 'system', FALSE, 'system'),
('缓存启用', 'cache.enabled', 'true', 'cache', FALSE, 'system');

-- 插入管理员用户 (密码: admin123)
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `email`, `status`, `create_by`) VALUES
('admin', '$2a$10$N.ZQjcchQOhD/ZenIpwZBOdRF9/9bN1P.iNbN9z8N9Z6N9Z6N9Z6N9', '系统管理员', 'admin@fastweb.com', 'ACTIVE', 'system'),
('demo', '$2a$10$N.ZQjcchQOhD/ZenIpwZBOdRF9/9bN1P.iNbN9z8N9Z6N9Z6N9Z6N9', '演示用户', 'demo@fastweb.com', 'ACTIVE', 'system');

-- 插入角色数据
INSERT INTO `sys_role` (`role_name`, `role_code`, `role_desc`, `sort_order`, `create_by`) VALUES
('超级管理员', 'SUPER_ADMIN', '拥有系统所有权限', 1, 'system'),
('系统管理员', 'ADMIN', '系统管理员权限', 2, 'system'),
('普通用户', 'USER', '普通用户权限', 3, 'system');

-- 插入权限数据
INSERT INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `resource_path`, `permission_desc`) VALUES
('用户查询', 'user:read', 'API', '/api/user/**', '查询用户信息'),
('用户创建', 'user:create', 'API', '/api/user', '创建用户'),
('用户更新', 'user:update', 'API', '/api/user/**', '更新用户信息'),
('用户删除', 'user:delete', 'API', '/api/user/**', '删除用户'),
('角色查询', 'role:read', 'API', '/api/role/**', '查询角色信息'),
('角色管理', 'role:manage', 'API', '/api/role/**', '角色管理'),
('权限查询', 'permission:read', 'API', '/api/permission/**', '查询权限信息'),
('系统配置', 'system:config', 'API', '/api/system/**', '系统配置管理'),
('审计日志', 'audit:read', 'API', '/api/audit/**', '查询审计日志'),
('系统监控', 'monitor:read', 'API', '/api/monitor/**', '系统监控');

-- 关联管理员用户和角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1), (2, 3);

-- 关联角色和权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
-- 超级管理员拥有所有权限
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10),
-- 普通用户只有查询权限
(3, 1), (3, 5), (3, 7);