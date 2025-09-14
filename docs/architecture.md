# FastWeb 架构设计文档

## 1. 总体架构

FastWeb采用模块化的分层架构设计，主要分为三大层次：

```
┌─────────────────────────────────────────┐
│              应用层 (App Layer)          │
│  ┌─────────────────────────────────────┐ │
│  │        fastweb-app                  │ │
│  │   • 应用启动配置                     │ │
│  │   • 全局配置管理                     │ │
│  │   • 自动装配                        │ │
│  └─────────────────────────────────────┘ │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│             业务层 (Biz Layer)           │
│  ┌─────────────────────────────────────┐ │
│  │      fastweb-biz-system             │ │
│  │   • 系统管理                        │ │
│  │   • 用户管理                        │ │
│  │   • 权限管理                        │ │
│  └─────────────────────────────────────┘ │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│             核心层 (Core Layer)          │
│  ┌──────────┬──────────┬──────────────┐ │
│  │ Common   │  Data    │  Exception   │ │
│  ├──────────┼──────────┼──────────────┤ │
│  │ Cache    │ Security │  Tenant      │ │
│  ├──────────┼──────────┼──────────────┤ │
│  │ Storage  │ Message  │  Monitor     │ │
│  ├──────────┼──────────┼──────────────┤ │
│  │ Task     │ Audit    │  Doc         │ │
│  └──────────┴──────────┴──────────────┘ │
└─────────────────────────────────────────┘
```

## 2. 模块依赖关系

```mermaid
graph TB
    App[fastweb-app] --> Biz[fastweb-biz]
    App --> Core[fastweb-core-*]
    Biz --> Core
    
    subgraph "Core Modules"
        Common[core-common]
        Data[core-data] --> Common
        Exception[core-exception] --> Common
        Cache[core-cache] --> Common
        Security[core-security] --> Common
        Tenant[core-tenant] --> Common
        Storage[core-storage] --> Common
        Message[core-message] --> Common
        Monitor[core-monitor] --> Common
        Task[core-task] --> Common
        Audit[core-audit] --> Common
        Doc[core-doc] --> Common
    end
```

## 3. 核心模块详细设计

### 3.1 fastweb-core-common

**职责**: 提供框架的基础组件和工具类

**主要组件**:
- `ApiResult<T>`: 统一API响应格式
- `PageQuery`/`PageResult<T>`: 分页查询支持
- `StringUtils`, `DateUtils`: 常用工具类
- `CommonConstants`: 公共常量
- `ConfigUtils`: 配置管理工具

**设计模式**:
- 建造者模式: `PageResult.builder()`
- 工厂模式: `ApiResult.success()`

### 3.2 fastweb-core-data

**职责**: 数据访问层抽象和MyBatis-Plus集成

**主要组件**:
- `BaseServiceImpl<M, T>`: 通用CRUD服务实现
- `DataSourceConfig`: 动态数据源配置
- `MybatisPlusConfig`: MyBatis-Plus配置

**特性**:
- 分页查询优化
- SQL执行监控
- 多数据源支持
- 自动填充字段

### 3.3 fastweb-core-security

**职责**: 安全认证和授权管理

**主要组件**:
- `@PreAuthorize`: 权限控制注解
- `AuthUtils`: 认证工具类
- `SaTokenConfig`: Sa-Token配置
- `PasswordEncoder`: 密码加密

**安全特性**:
- JWT Token管理
- 权限表达式支持
- 密码加密存储
- 会话管理

### 3.4 fastweb-core-cache

**职责**: 多级缓存管理

**架构**:
```
Application
    ↓
L1 Cache (Caffeine) → L2 Cache (Redis)
    ↓                      ↓
Local Memory          Remote Storage
```

**主要组件**:
- `CacheUtils`: 缓存操作工具
- `CacheConfig`: 缓存配置
- 多级缓存策略

### 3.5 fastweb-core-tenant

**职责**: 多租户数据隔离

**隔离策略**:
- 数据库级隔离: 不同租户使用不同数据库
- 表级隔离: 通过tenant_id字段隔离
- 应用级隔离: 通过租户上下文隔离

**主要组件**:
- `TenantContext`: 租户上下文
- `TenantUtils`: 租户工具类
- `@TenantIgnore`: 跨租户操作注解

## 4. 数据流架构

### 4.1 请求处理流程

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant Service
    participant Cache
    participant Database
    
    Client->>Controller: HTTP Request
    Controller->>Service: Business Logic
    Service->>Cache: Check Cache
    alt Cache Hit
        Cache-->>Service: Return Data
    else Cache Miss
        Service->>Database: Query Data
        Database-->>Service: Return Data
        Service->>Cache: Update Cache
    end
    Service-->>Controller: Business Result
    Controller-->>Client: HTTP Response (ApiResult)
```

### 4.2 异常处理流程

```mermaid
graph LR
    A[异常发生] --> B{异常类型}
    B -->|业务异常| C[BusinessException]
    B -->|系统异常| D[SystemException]
    B -->|验证异常| E[ValidationException]
    C --> F[GlobalExceptionHandler]
    D --> F
    E --> F
    F --> G[统一响应格式]
    G --> H[返回客户端]
```

## 5. 缓存架构

### 5.1 多级缓存策略

```mermaid
graph TB
    subgraph "Application"
        App[应用程序]
    end
    
    subgraph "L1 Cache"
        Caffeine[Caffeine<br/>本地缓存]
    end
    
    subgraph "L2 Cache"
        Redis[Redis<br/>分布式缓存]
    end
    
    subgraph "Database"
        MySQL[MySQL<br/>持久存储]
    end
    
    App --> Caffeine
    Caffeine --> Redis
    Redis --> MySQL
```

**缓存策略**:
- L1 (Caffeine): 热点数据，毫秒级访问
- L2 (Redis): 共享缓存，支持分布式
- 缓存穿透保护
- 缓存雪崩预防

### 5.2 缓存更新策略

- **写入时更新**: 数据写入时主动更新缓存
- **定时刷新**: 定期刷新缓存数据
- **懒加载**: 缓存失效时重新加载

## 6. 安全架构

### 6.1 认证授权流程

```mermaid
sequenceDiagram
    participant User
    participant Gateway
    participant Auth
    participant Service
    
    User->>Gateway: Login Request
    Gateway->>Auth: Validate Credentials
    Auth-->>Gateway: JWT Token
    Gateway-->>User: Token Response
    
    User->>Gateway: Business Request + Token
    Gateway->>Auth: Validate Token
    Auth-->>Gateway: User Info
    Gateway->>Service: Authorized Request
    Service-->>Gateway: Business Response
    Gateway-->>User: Response
```

### 6.2 权限控制

**RBAC模型**:
- User (用户): 系统用户
- Role (角色): 用户角色
- Permission (权限): 操作权限
- Resource (资源): 受保护资源

**权限表达式**:
```java
@PreAuthorize("hasRole('ADMIN')")
@PreAuthorize("hasPermission('user', 'read')")
@PreAuthorize("@authService.canAccess(#userId)")
```

## 7. 消息架构

### 7.1 消息发送流程

```mermaid
graph LR
    A[业务系统] --> B[MessageService]
    B --> C{消息类型}
    C -->|邮件| D[EmailSender]
    C -->|短信| E[SmsSender]
    C -->|站内信| F[InternalSender]
    D --> G[邮件服务商]
    E --> H[短信服务商]
    F --> I[内部消息队列]
```

### 7.2 消息模板

支持多种消息模板：
- 文本模板
- HTML模板
- 多语言模板
- 动态参数替换

## 8. 监控架构

### 8.1 监控指标

**系统指标**:
- CPU使用率
- 内存使用率
- 磁盘空间
- 网络流量

**应用指标**:
- 请求数量/响应时间
- 错误率
- 数据库连接池
- 缓存命中率

**业务指标**:
- 用户活跃度
- 业务操作统计
- 自定义业务指标

### 8.2 监控数据流

```mermaid
graph TB
    A[应用实例] --> B[Metrics收集]
    B --> C[时序数据库]
    C --> D[监控面板]
    B --> E[告警系统]
    E --> F[通知渠道]
```

## 9. 部署架构

### 9.1 单体部署

```mermaid
graph TB
    subgraph "服务器"
        A[FastWeb App<br/>Port: 8080]
        B[MySQL<br/>Port: 3306]
        C[Redis<br/>Port: 6379]
        D[MinIO<br/>Port: 9000]
    end
    
    E[负载均衡器] --> A
```

### 9.2 容器化部署

```yaml
services:
  app:
    image: fastweb:latest
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - redis
      - minio
      
  mysql:
    image: mysql:8.0
    
  redis:
    image: redis:7-alpine
    
  minio:
    image: minio/minio
```

## 10. 性能优化

### 10.1 数据库优化

- 索引优化
- 连接池配置
- 读写分离
- 分库分表

### 10.2 缓存优化

- 多级缓存
- 缓存预热
- 缓存击穿保护
- 热点数据识别

### 10.3 应用优化

- 异步处理
- 批量操作
- 资源池化
- JVM调优

## 11. 扩展性设计

### 11.1 模块扩展

新增业务模块的步骤：
1. 创建模块目录结构
2. 配置Maven依赖
3. 实现业务逻辑
4. 集成到主应用

### 11.2 组件扩展

核心组件支持插件化扩展：
- 存储提供者扩展
- 消息发送器扩展
- 认证提供者扩展
- 缓存提供者扩展

### 11.3 配置扩展

支持多种配置方式：
- 配置文件
- 环境变量
- 配置中心
- 数据库配置

---

此架构设计确保了系统的可维护性、可扩展性和高性能，为企业级应用开发提供了坚实的基础。