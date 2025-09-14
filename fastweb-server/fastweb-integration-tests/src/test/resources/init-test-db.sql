-- 集成测试数据库初始化脚本

-- 创建系统配置表
CREATE TABLE IF NOT EXISTS sys_config (
    config_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_name VARCHAR(100) NOT NULL COMMENT '配置名称',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键名',
    config_value TEXT COMMENT '配置键值',
    config_type VARCHAR(50) DEFAULT 'system' COMMENT '配置类型',
    is_system BOOLEAN DEFAULT FALSE COMMENT '是否系统内置',
    remark VARCHAR(500) COMMENT '备注',
    create_by VARCHAR(50) COMMENT '创建者',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) COMMENT '更新者',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BOOLEAN DEFAULT FALSE COMMENT '删除标志'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 插入测试数据
INSERT INTO sys_config (config_name, config_key, config_value, config_type, is_system, create_by) VALUES
('系统名称', 'system.name', 'FastWeb测试系统', 'system', TRUE, 'system'),
('系统版本', 'system.version', '1.0.0', 'system', TRUE, 'system'),
('缓存启用', 'cache.enabled', 'true', 'cache', FALSE, 'admin'),
('会话超时', 'session.timeout', '3600', 'security', FALSE, 'admin');

-- 创建审计日志表（如果需要）
CREATE TABLE IF NOT EXISTS audit_log (
    log_id VARCHAR(50) PRIMARY KEY,
    operation_type VARCHAR(20) NOT NULL COMMENT '操作类型',
    module VARCHAR(50) COMMENT '模块',
    function VARCHAR(100) COMMENT '功能',
    description VARCHAR(200) COMMENT '描述',
    result VARCHAR(20) COMMENT '操作结果',
    user_id VARCHAR(50) COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    client_ip VARCHAR(50) COMMENT '客户端IP',
    user_agent VARCHAR(500) COMMENT '用户代理',
    request_uri VARCHAR(200) COMMENT '请求URI',
    request_method VARCHAR(10) COMMENT '请求方法',
    request_params TEXT COMMENT '请求参数',
    response_data TEXT COMMENT '响应数据',
    before_data TEXT COMMENT '变更前数据',
    after_data TEXT COMMENT '变更后数据',
    changed_fields VARCHAR(500) COMMENT '变更字段',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    duration BIGINT COMMENT '执行时长(ms)',
    error_message VARCHAR(1000) COMMENT '错误信息'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审计日志表';