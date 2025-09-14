# FastWeb 项目分析

## 概述

FastWeb 是一个基于 Spring Boot 3.3.5 的企业级多模块 Web 开发框架，旨在提供一套可扩展、可维护、模块化的基础架构。项目采用现代化的技术栈，集成了认证鉴权、缓存管理、数据访问、多租户支持等企业级功能。

## 技术栈

### 核心框架
- **Spring Boot**: 3.3.5（主框架）
- **Java**: 17（运行环境）
- **Maven**: 项目构建工具

### 数据持久化
- **MyBatis-Plus**: 3.5.12（ORM框架）
- **MySQL**: 9.4.0（关系型数据库）
- **Dynamic Datasource**: 4.3.1（多数据源支持）
- **Flyway**: 11.11.0（数据库迁移）
- **P6Spy**: 3.9.1（SQL监控）

### 缓存与消息
- **Redisson**: 3.50.0（Redis客户端）
- **Caffeine**: 本地缓存（多级缓存）

### 安全认证
- **Sa-Token**: 1.37.0（认证授权框架）

### 文件存储
- **MinIO**: 8.2.1（对象存储服务）

### 开发工具
- **Lombok**: 1.18.30（代码生成）
- **MapStruct**: 1.5.5（对象映射）
- **Hutool**: 5.8.39（工具类库）
- **Knife4j**: 4.5.0（API文档）

### 测试框架
- **TestContainers**: 1.19.8（集成测试）

## 架构设计

### 模块架构

```mermaid
graph TB
    subgraph "FastWeb 应用架构"
        APP[fastweb-app<br/>应用启动层]
        BIZ[fastweb-biz<br/>业务逻辑层]
        CORE[fastweb-core<br/>核心功能层]
    end
    
    subgraph "Core 模块"
        COMMON[core-common<br/>公共基础]
        DATA[core-data<br/>数据访问]
        SECURITY[core-security<br/>安全认证]
        CACHE[core-cache<br/>缓存管理]
        STORAGE[core-storage<br/>文件存储]
        MESSAGE[core-message<br/>消息通信]
        TENANT[core-tenant<br/>多租户]
        MONITOR[core-monitor<br/>监控观测]
        EXCEPTION[core-exception<br/>异常处理]
        TASK[core-task<br/>任务调度]
        AUDIT[core-audit<br/>审计日志]
        DOC[core-doc<br/>文档生成]
    end
    
    APP --> BIZ
    BIZ --> CORE
    CORE --> COMMON
    CORE --> DATA
    CORE --> SECURITY
    CORE --> CACHE
    CORE --> STORAGE
    CORE --> MESSAGE
    CORE --> TENANT
    CORE --> MONITOR
    CORE --> EXCEPTION
    CORE --> TASK
    CORE --> AUDIT
    CORE --> DOC
```

### 分层架构

```mermaid
graph LR
    subgraph "分层架构"
        CONTROLLER[Controller层<br/>API接口]
        SERVICE[Service层<br/>业务逻辑]
        MAPPER[Mapper层<br/>数据访问]
        DB[(数据库)]
    end
    
    subgraph "数据对象"
        FORM[Form<br/>表单对象]
        DTO[DTO<br/>传输对象]
        VO[VO<br/>视图对象]
        PO[PO<br/>持久对象]
        QO[QO<br/>查询对象]
    end
    
    CONTROLLER --> SERVICE
    SERVICE --> MAPPER
    MAPPER --> DB
    
    FORM --> CONTROLLER
    CONTROLLER --> VO
    SERVICE --> DTO
    MAPPER --> PO
    MAPPER --> QO
```

## 核心功能模块

### 数据访问层（core-data）
- **功能**: 基于 MyBatis-Plus 的数据访问增强
- **特性**:
  - 多数据源支持
  - 自动填充（CreatedBy、UpdatedBy等）
  - 逻辑删除
  - 分页查询
  - SQL性能监控（P6Spy）

### 安全认证（core-security）
- **功能**: 基于 Sa-Token 的认证授权体系
- **特性**:
  - 用户登录/登出
  - 权限检查
  - 角色管理
  - 表达式权限引擎
  - 踢下线功能

```mermaid
sequenceDiagram
    participant C as Client
    participant AC as AuthController
    participant AS as AuthService
    participant SU as SecurityUtils
    participant ST as Sa-Token
    
    C->>AC: 登录请求
    AC->>AS: login(loginDTO)
    AS->>AS: validateCredentials()
    AS->>SU: login(loginUser)
    SU->>ST: StpUtil.login()
    ST-->>SU: 生成Token
    SU-->>AS: 返回Token
    AS-->>AC: 返回登录结果
    AC-->>C: 返回Token
```

### 缓存管理（core-cache）
- **功能**: 多级缓存解决方案
- **特性**:
  - Redis 分布式缓存
  - Caffeine 本地缓存
  - 缓存注解支持
  - 分布式锁
  - 缓存统计

### 多租户支持（core-tenant）
- **功能**: SaaS 化的多租户架构
- **特性**:
  - 数据隔离
  - 租户上下文
  - 动态数据源路由
  - 租户感知缓存

### 文件存储（core-storage）
- **功能**: 统一的文件存储接口
- **特性**:
  - 本地存储
  - MinIO 对象存储
  - 文件上传/下载
  - 存储策略配置

### 监控观测（core-monitor）
- **功能**: 应用性能监控
- **特性**:
  - 系统信息收集
  - JVM 监控
  - 数据库连接监控
  - 自定义指标

### 异常处理（core-exception）
- **功能**: 统一的异常处理机制
- **特性**:
  - 全局异常捕获
  - 统一响应格式
  - 业务异常和系统异常分类

## 数据对象设计

### 对象分类规范

| 对象类型 | 命名规范 | 使用场景 | 示例 |
|---------|----------|----------|------|
| **Form** | XxxCreateForm | 前端表单对象（需校验） | LoginForm |
| **DTO** | XxxDTO | 业务层传输对象 | LoginDTO |
| **VO** | XxxVO | 响应视图对象 | LoginVO |
| **QO** | XxxQO | 查询参数对象 | UserQueryQO |
| **PO** | XxxPO | 持久化映射对象 | UserPO |

### 数据流转

```mermaid
graph LR
    Form --> |参数校验| DTO
    DTO --> |业务处理| DTO
    DTO --> |数据映射| PO
    PO --> |查询结果| DTO
    DTO --> |视图转换| VO
    
    subgraph "Controller层"
        Form
        VO
    end
    
    subgraph "Service层"
        DTO
    end
    
    subgraph "Mapper层"
        PO
        QO[QO<br/>查询对象]
    end
```

## 配置管理

### 应用配置
- **服务端口**: 8080
- **上下文路径**: /
- **数据库**: H2 内存数据库（开发环境）
- **Redis**: 可选配置（未配置时使用内存缓存）

### 框架配置
- **缓存配置**: 默认启用，支持本地和 Redis 缓存
- **认证配置**: Sa-Token UUID 模式，30天超时
- **文档配置**: Knife4j API 文档
- **监控配置**: Actuator 端点暴露

## 开发规范

### 包结构规范
```
com.company.fastweb.core.{模块名}
├── config/                    # 配置类
├── controller/                # 控制层
├── service/                   # 业务逻辑层
├── mapper/                    # 数据访问层
├── model/                     # 数据模型
│   ├── form/                  # 表单对象
│   ├── dto/                   # 数据传输对象
│   ├── vo/                    # 视图对象
│   ├── po/                    # 持久化对象
│   └── qo/                    # 查询对象
├── converter/                 # 对象转换器
├── enums/                     # 枚举类
├── exception/                 # 异常类
└── util/                      # 工具类
```

### 编码规范
- 使用 MapStruct 进行对象转换
- Controller 层统一返回 ApiResult 格式
- 使用 Bean Validation 进行参数校验
- 异常统一由全局异常处理器处理

## 部署与运维

### 构建命令
```bash
# 编译打包
mvn clean install

# 本地运行
mvn spring-boot:run
```

### 运行环境
- **JDK**: 17+
- **Maven**: 3.x
- **Redis**: 7.x（可选）
- **MySQL**: 8.0+（生产环境）

### 容器化支持
- 支持 Docker 镜像构建
- 适配 Kubernetes 部署
- 提供 Docker Compose 本地环境

## 扩展性设计

### 模块扩展
- 采用 Spring Boot 自动配置机制
- 支持条件化装配
- 提供扩展点和回调接口

### 插件化架构
- 各 core 模块可独立使用
- 支持模块的动态加载和卸载
- 提供统一的配置和管理接口

## 总结

FastWeb 项目通过模块化架构和现代化技术栈，构建了一个完整的企业级开发框架。其核心优势包括：

1. **模块化设计**: 功能模块独立，职责清晰
2. **技术栈现代化**: 基于 Spring Boot 3 和 Java 17
3. **企业级特性**: 支持多租户、监控、审计等
4. **开发效率**: 提供丰富的工具和约定
5. **扩展性强**: 支持插件化和定制化开发

该框架适用于中大型企业的 Web 应用开发，能够显著提升开发效率和系统质量。