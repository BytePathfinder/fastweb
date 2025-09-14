# FastWeb 开发指南

## 1. 开发环境搭建

### 1.1 必需软件

| 软件 | 版本要求 | 说明 |
|------|----------|------|
| JDK | 17+ | OpenJDK或Oracle JDK |
| Maven | 3.6+ | 项目构建工具 |
| MySQL | 8.0+ | 主数据库 |
| Redis | 6.0+ | 缓存数据库 |
| Git | 2.0+ | 版本控制 |
| IDE | - | 推荐IntelliJ IDEA |

### 1.2 IDE配置

#### IntelliJ IDEA

1. **导入项目**
   ```
   File -> Open -> 选择项目根目录
   ```

2. **Maven配置**
   ```
   File -> Settings -> Build -> Build Tools -> Maven
   - Maven home directory: 设置Maven安装路径
   - User settings file: 配置settings.xml
   ```

3. **代码格式化**
   ```
   File -> Settings -> Editor -> Code Style -> Java
   导入项目根目录下的 code-style.xml
   ```

4. **Lombok插件**
   ```
   File -> Settings -> Plugins
   搜索并安装 Lombok 插件
   ```

### 1.3 数据库初始化

```sql
-- 创建数据库
CREATE DATABASE fastweb DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户
CREATE USER 'fastweb'@'%' IDENTIFIED BY 'fastweb123';
GRANT ALL PRIVILEGES ON fastweb.* TO 'fastweb'@'%';
FLUSH PRIVILEGES;
```

## 2. 项目结构

```
fastweb/
├── README.md                    # 项目说明
├── docs/                       # 文档目录
├── fastweb-server/             # 服务端代码
│   ├── fastweb-app/            # 应用启动模块
│   ├── fastweb-biz/            # 业务逻辑模块
│   ├── fastweb-core/           # 核心功能模块
│   ├── fastweb-integration-tests/ # 集成测试
│   └── pom.xml                 # 根项目配置
├── docker/                     # Docker相关文件
└── scripts/                    # 脚本文件
```

### 2.1 核心模块说明

| 模块 | 说明 | 主要功能 |
|------|------|----------|
| fastweb-core-common | 公共基础组件 | 统一响应、分页、工具类 |
| fastweb-core-data | 数据访问层 | MyBatis-Plus集成、CRUD |
| fastweb-core-cache | 缓存管理 | Redis、Caffeine多级缓存 |
| fastweb-core-security | 安全认证 | Sa-Token、JWT、权限控制 |
| fastweb-core-storage | 文件存储 | MinIO对象存储 |
| fastweb-core-message | 消息通信 | 邮件、短信、站内消息 |

## 3. 编码规范

### 3.1 命名规范

#### 包命名
```java
com.company.fastweb.{module}.{layer}.{business}

// 示例
com.company.fastweb.core.common.util
com.company.fastweb.biz.system.service
com.company.fastweb.app.config
```

#### 类命名
```java
// Controller类
@RestController
public class UserController {}

// Service接口
public interface UserService {}

// Service实现类
@Service
public class UserServiceImpl implements UserService {}

// Entity类
@Entity
public class User {}

// DTO类
public class UserDTO {}

// VO类
public class UserVO {}
```

#### 方法命名
```java
// CRUD操作
public User getUserById(Long id) {}
public List<User> getUserList() {}
public PageResult<User> getUserPage(PageQuery query) {}
public boolean createUser(User user) {}
public boolean updateUser(User user) {}
public boolean deleteUser(Long id) {}

// 业务操作
public boolean enableUser(Long id) {}
public boolean disableUser(Long id) {}
public boolean resetPassword(Long id) {}
```

### 3.2 注释规范

#### 类注释
```java
/**
 * 用户管理服务实现类
 * 提供用户的增删改查、状态管理等功能
 *
 * @author FastWeb
 * @since 1.0.0
 */
@Service
public class UserServiceImpl implements UserService {
}
```

#### 方法注释
```java
/**
 * 根据用户ID获取用户信息
 *
 * @param id 用户ID
 * @return 用户信息，如果不存在返回null
 * @throws IllegalArgumentException 当ID为null或小于等于0时
 */
public User getUserById(Long id) {
    // 方法实现
}
```

### 3.3 异常处理

#### 业务异常
```java
// 定义业务异常
public class UserNotFoundException extends BusinessException {
    public UserNotFoundException(String message) {
        super(ErrorCode.USER_NOT_FOUND, message);
    }
}

// 抛出业务异常
if (user == null) {
    throw new UserNotFoundException("用户不存在: " + id);
}
```

#### 全局异常处理
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(BusinessException.class)
    public ApiResult<Void> handleBusinessException(BusinessException e) {
        return ApiResult.error(e.getCode(), e.getMessage());
    }
}
```

## 4. 开发最佳实践

### 4.1 Controller层

```java
@RestController
@RequestMapping("/api/user")
@Validated
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 分页查询用户
     */
    @GetMapping("/page")
    public ApiResult<PageResult<User>> getUserPage(
            @Valid PageQuery pageQuery,
            @RequestParam(required = false) String username) {
        
        PageResult<User> result = userService.getUserPage(pageQuery, username);
        return ApiResult.success("查询成功", result);
    }
    
    /**
     * 创建用户
     */
    @PostMapping
    public ApiResult<Void> createUser(@Valid @RequestBody UserCreateForm form) {
        boolean success = userService.createUser(form);
        return success ? ApiResult.success("创建成功") : ApiResult.error("创建失败");
    }
}
```

### 4.2 Service层

```java
@Service
@Transactional(rollbackFor = Exception.class)
public class UserServiceImpl extends BaseServiceImpl<UserMapper, User> implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    @Cacheable(value = "user", key = "#id")
    public User getUserById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }
        
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new UserNotFoundException("用户不存在: " + id);
        }
        
        return user;
    }
    
    @Override
    @CacheEvict(value = "user", key = "#user.id")
    public boolean updateUser(User user) {
        ValidateUtils.notNull(user, "用户信息不能为空");
        ValidateUtils.notNull(user.getId(), "用户ID不能为空");
        
        int rows = userMapper.updateById(user);
        return rows > 0;
    }
}
```

### 4.3 数据访问层

```java
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    User selectByUsername(@Param("username") String username);
    
    /**
     * 分页查询用户
     */
    IPage<User> selectUserPage(IPage<User> page, @Param("query") UserQuery query);
}
```

### 4.4 实体类设计

```java
@Data
@TableName("sys_user")
public class User {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 20, message = "用户名长度必须在4-20个字符之间")
    private String username;
    
    @JsonIgnore
    private String password;
    
    @Email(message = "邮箱格式不正确")
    private String email;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Boolean deleted;
}
```

## 5. 配置管理

### 5.1 多环境配置

```yaml
# application.yml (主配置)
spring:
  profiles:
    active: @spring.profiles.active@
  application:
    name: fastweb

# application-dev.yml (开发环境)
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/fastweb_dev
    username: root
    password: root123
  redis:
    host: localhost
    port: 6379

# application-prod.yml (生产环境)
spring:
  datasource:
    url: jdbc:mysql://prod-mysql:3306/fastweb
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  redis:
    host: ${REDIS_HOST}
    port: ${REDIS_PORT}
```

### 5.2 自定义配置

```java
@ConfigurationProperties(prefix = "fastweb.business")
@Data
public class BusinessProperties {
    
    /**
     * 业务开关
     */
    private boolean enabled = true;
    
    /**
     * 超时时间(秒)
     */
    private int timeout = 30;
    
    /**
     * 重试次数
     */
    private int retryCount = 3;
    
    /**
     * 邮件配置
     */
    private Email email = new Email();
    
    @Data
    public static class Email {
        private String from;
        private String subject;
        private String template;
    }
}
```

## 6. 测试开发

### 6.1 单元测试

```java
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    
    @Mock
    private UserMapper userMapper;
    
    @InjectMocks
    private UserServiceImpl userService;
    
    @Test
    @DisplayName("根据ID查询用户 - 成功")
    void testGetUserById_Success() {
        // Given
        Long userId = 1L;
        User expectedUser = new User();
        expectedUser.setId(userId);
        expectedUser.setUsername("testuser");
        
        when(userMapper.selectById(userId)).thenReturn(expectedUser);
        
        // When
        User actualUser = userService.getUserById(userId);
        
        // Then
        assertThat(actualUser).isNotNull();
        assertThat(actualUser.getId()).isEqualTo(userId);
        assertThat(actualUser.getUsername()).isEqualTo("testuser");
        
        verify(userMapper).selectById(userId);
    }
    
    @Test
    @DisplayName("根据ID查询用户 - 用户不存在")
    void testGetUserById_UserNotFound() {
        // Given
        Long userId = 999L;
        when(userMapper.selectById(userId)).thenReturn(null);
        
        // When & Then
        assertThatThrownBy(() -> userService.getUserById(userId))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("用户不存在: " + userId);
    }
}
```

### 6.2 集成测试

```java
@FastWebIntegrationTest
class UserControllerIntegrationTest extends BaseIntegrationTest {
    
    @Test
    @DisplayName("创建用户 - 成功")
    void testCreateUser_Success() throws Exception {
        // Given
        UserCreateForm form = new UserCreateForm();
        form.setUsername("newuser");
        form.setEmail("newuser@example.com");
        form.setPassword("password123");
        
        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                getApiUrl("/user"),
                form,
                String.class
        );
        
        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        
        JsonNode jsonNode = objectMapper.readTree(response.getBody());
        assertThat(jsonNode.get("code").asInt()).isEqualTo(200);
        assertThat(jsonNode.get("message").asText()).isEqualTo("创建成功");
    }
}
```

## 7. 调试技巧

### 7.1 日志配置

```yaml
logging:
  level:
    com.company.fastweb: DEBUG
    org.springframework.security: DEBUG
    org.springframework.cache: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"
  file:
    name: logs/fastweb.log
```

### 7.2 远程调试

```bash
# 启动应用时添加JVM参数
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005 -jar fastweb-app.jar

# 或在IDE中配置远程调试
Host: localhost
Port: 5005
```

### 7.3 性能分析

```java
// 使用StopWatch测量执行时间
@Service
public class UserServiceImpl {
    
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    
    public PageResult<User> getUserPage(PageQuery query) {
        StopWatch stopWatch = new StopWatch("getUserPage");
        stopWatch.start();
        
        try {
            // 业务逻辑
            PageResult<User> result = doGetUserPage(query);
            
            stopWatch.stop();
            logger.info("获取用户分页数据耗时: {}ms", stopWatch.getTotalTimeMillis());
            
            return result;
        } catch (Exception e) {
            stopWatch.stop();
            logger.error("获取用户分页数据失败，耗时: {}ms", stopWatch.getTotalTimeMillis(), e);
            throw e;
        }
    }
}
```

## 8. 常见问题

### 8.1 依赖冲突

```xml
<!-- 排除冲突的依赖 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
    <exclusions>
        <exclusion>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-tomcat</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

### 8.2 缓存问题

```java
// 清空缓存
@Autowired
private CacheManager cacheManager;

public void clearCache(String cacheName) {
    Cache cache = cacheManager.getCache(cacheName);
    if (cache != null) {
        cache.clear();
    }
}
```

### 8.3 事务问题

```java
// 事务在同一个类内部调用时不生效，需要通过代理调用
@Service
public class UserServiceImpl {
    
    @Autowired
    private UserService self; // 注入自己的代理对象
    
    public void methodA() {
        // 业务逻辑
        self.methodB(); // 通过代理调用，事务生效
    }
    
    @Transactional
    public void methodB() {
        // 事务方法
    }
}
```

## 9. 部署指南

### 9.1 构建项目

```bash
# 编译项目
mvn clean compile

# 运行测试
mvn test

# 打包项目
mvn clean package -Dmaven.test.skip=true

# 构建Docker镜像
docker build -t fastweb:1.0.0 .
```

### 9.2 部署配置

```yaml
# docker-compose.yml
version: '3.8'
services:
  app:
    image: fastweb:1.0.0
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - DB_HOST=mysql
      - DB_USERNAME=fastweb
      - DB_PASSWORD=fastweb123
      - REDIS_HOST=redis
    depends_on:
      - mysql
      - redis
```

---

遵循以上开发指南，可以确保代码质量和开发效率，建立统一的开发标准。