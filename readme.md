# FastWeb - 企业级多模块Web开发框架

![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)
![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen.svg)
![Build Status](https://img.shields.io/badge/build-passing-brightgreen.svg)

FastWeb是一个基于Spring Boot 3.3.5的企业级多模块Web开发框架，旨在提供开箱即用的企业应用开发解决方案。

## 🚀 特性

### 🏗️ 模块化架构
- **fastweb-core**: 核心功能模块，包含通用组件和基础服务
- **fastweb-biz**: 业务逻辑模块，包含业务相关的服务和实体
- **fastweb-app**: 应用启动模块，负责应用的启动和配置

### 🔧 核心功能

#### 📋 基础组件 (fastweb-core-common)
- 统一响应结果封装 (`ApiResult`)
- 分页查询支持 (`PageQuery`, `PageResult`)
- 常用工具类集合 (`StringUtils`, `DateUtils`, `ValidationUtils`)
- 基础常量和配置管理

#### 🗄️ 数据访问 (fastweb-core-data)
- MyBatis-Plus 3.5.12 集成
- 通用CRUD操作封装
- 动态数据源支持
- 分页查询优化
- SQL监控和性能统计

#### ⚠️ 异常处理 (fastweb-core-exception)
- 全局异常处理器
- 统一错误码管理
- 业务异常体系
- 异常信息国际化

#### 🚀 缓存管理 (fastweb-core-cache)
- Redis + Caffeine 多级缓存
- 缓存注解支持
- 缓存命名空间管理
- 自动失效策略

#### 🔐 安全认证 (fastweb-core-security)
- Sa-Token 1.37.0 认证框架
- JWT令牌管理
- 权限控制注解
- 密码加密工具
- 用户认证拦截器

#### 🏢 多租户 (fastweb-core-tenant)
- 租户数据隔离
- 租户上下文管理
- 跨租户操作支持
- 租户配置管理

#### 📁 文件存储 (fastweb-core-storage)
- MinIO 8.2.1 对象存储
- 文件上传下载
- 预签名URL生成
- 存储桶管理
- 批量操作支持

#### 📨 消息通信 (fastweb-core-message)
- 多渠道消息发送（邮件、短信、站内消息）
- 消息模板管理
- 异步消息处理
- 消息发送器抽象

#### 📊 监控观测 (fastweb-core-monitor)
- 系统指标收集（CPU、内存、磁盘）
- JVM监控
- 应用健康检查
- 性能指标统计

#### ⏰ 任务调度 (fastweb-core-task)
- Spring ScheduledExecutorService
- Cron表达式支持
- 任务生命周期管理
- 任务执行历史

#### 📝 审计日志 (fastweb-core-audit)
- AOP切面自动记录
- 操作日志模型
- 参数过滤机制
- 异步日志记录

#### 📚 API文档 (fastweb-core-doc)
- Knife4j 4.5.0 集成
- OpenAPI 3.0规范
- 自动文档生成
- 分组管理
- 文档导出功能

## 🛠️ 技术栈

| 技术 | 版本 | 描述 |
|------|------|------|
| Java | 17 | 基础运行环境 |
| Spring Boot | 3.3.5 | 主框架 |
| MyBatis-Plus | 3.5.12 | ORM框架 |
| Sa-Token | 1.37.0 | 认证授权 |
| MySQL | 9.4.0 | 数据库 |
| Redis | 7+ | 缓存服务 |
| MinIO | 8.2.1 | 对象存储 |
| Knife4j | 4.5.0 | API文档 |
| Maven | 3.6+ | 构建工具 |

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- MinIO (可选)

### 1. 克隆项目

```bash
git clone https://github.com/your-org/fastweb.git
cd fastweb/fastweb-server
```

### 2. 配置数据库

创建数据库：
```sql
CREATE DATABASE fastweb DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 修改配置

编辑 `fastweb-app/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/fastweb?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8
    username: your_username
    password: your_password
  
  redis:
    host: localhost
    port: 6379
    password: your_redis_password
```

### 4. 编译运行

```bash
# 编译项目
mvn clean compile

# 运行应用
mvn spring-boot:run -pl fastweb-app
```

### 5. 访问应用

- 应用地址: http://localhost:8080
- API文档: http://localhost:8080/doc.html
- 健康检查: http://localhost:8080/actuator/health

## 📖 使用指南

### 创建业务模块

1. 在 `fastweb-biz` 下创建新的子模块
2. 继承基础的Service和Entity类
3. 使用统一的响应格式和异常处理

示例：
```java
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/list")
    public ApiResult<PageResult<User>> getUsers(PageQuery pageQuery) {
        PageResult<User> result = userService.getPage(pageQuery);
        return ApiResult.success("查询成功", result);
    }
}
```

### 使用缓存

```java
@Service
public class UserServiceImpl implements UserService {
    
    @Cacheable(value = "user", key = "#id")
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }
    
    @CacheEvict(value = "user", key = "#user.id")
    public void updateUser(User user) {
        userMapper.updateById(user);
    }
}
```

### 权限控制

```java
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users")
    public ApiResult<List<User>> getAllUsers() {
        // 管理员才能访问
        return ApiResult.success(userService.list());
    }
}
```

## 🧪 测试

### 运行单元测试
```bash
mvn test
```

### 运行集成测试
```bash
mvn verify -pl fastweb-integration-tests
```

集成测试使用Testcontainers，会自动启动MySQL和Redis容器。

## 📋 API文档

项目集成了Knife4j，启动应用后访问：
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- Knife4j文档: http://localhost:8080/doc.html

API文档按模块分组：
- **Core**: 核心模块API
- **Business**: 业务模块API  
- **Admin**: 管理模块API

## 🔧 配置说明

### 应用配置

主要配置文件位于 `fastweb-app/src/main/resources/`：

- `application.yml`: 主配置文件
- `application-dev.yml`: 开发环境配置
- `application-prod.yml`: 生产环境配置
- `application-test.yml`: 测试环境配置

### 模块配置

各核心模块都提供了独立的配置：

```yaml
fastweb:
  cache:
    enabled: true
    type: redis
  security:
    enabled: true
    jwt:
      secret: your-secret-key
      expire: 7200
  storage:
    type: minio
    endpoint: http://localhost:9000
    access-key: minioadmin
    secret-key: minioadmin
```

## 📊 监控

### 健康检查
```bash
curl http://localhost:8080/actuator/health
```

### 系统指标
```bash
curl http://localhost:8080/actuator/metrics
```

### 自定义监控
```bash
curl http://localhost:8080/api/monitor/system
```

## 🚀 部署

### Docker部署

```bash
# 构建镜像
docker build -t fastweb:1.0.0 .

# 运行容器
docker run -d \
  --name fastweb \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  fastweb:1.0.0
```

### Docker Compose

```yaml
version: '3.8'
services:
  fastweb:
    image: fastweb:1.0.0
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
    depends_on:
      - mysql
      - redis
  
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: fastweb
  
  redis:
    image: redis:7-alpine
```

## 🤝 贡献

欢迎提交Issue和Pull Request！

1. Fork项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送分支 (`git push origin feature/AmazingFeature`)
5. 创建Pull Request

## 📄 许可证

本项目采用Apache 2.0许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 📞 联系方式

- 项目主页: https://github.com/your-org/fastweb
- 文档地址: https://your-org.github.io/fastweb
- 问题反馈: https://github.com/your-org/fastweb/issues

---

⭐ 如果这个项目对你有帮助，请给它一个Star！