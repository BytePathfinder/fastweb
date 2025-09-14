# FastWeb API 使用文档

## 1. API概览

FastWeb提供了RESTful风格的API接口，支持JSON格式的数据交换。所有API都采用统一的响应格式。

### 1.1 基础信息

- **Base URL**: `http://localhost:8080/api`
- **Content-Type**: `application/json`
- **字符编码**: `UTF-8`
- **API版本**: `v1`

### 1.2 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1640995200000,
  "traceId": "trace-123456"
}
```

**响应字段说明**:
- `code`: 状态码，200表示成功，其他表示失败
- `message`: 响应消息
- `data`: 响应数据
- `timestamp`: 响应时间戳
- `traceId`: 请求追踪ID

### 1.3 错误码说明

| 错误码 | 说明 | 示例 |
|--------|------|------|
| 200 | 成功 | 操作成功 |
| 400 | 请求参数错误 | 缺少必需参数 |
| 401 | 未授权 | 需要登录 |
| 403 | 权限不足 | 无权限访问 |
| 404 | 资源不存在 | 用户不存在 |
| 500 | 服务器内部错误 | 系统异常 |

## 2. 认证和授权

### 2.1 获取访问令牌

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 7200,
    "refreshToken": "refresh_token_here"
  }
}
```

### 2.2 使用访问令牌

在请求头中添加Authorization字段：

```http
GET /api/user/profile
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

### 2.3 刷新令牌

```http
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "refresh_token_here"
}
```

## 3. 核心API接口

### 3.1 用户管理API

#### 获取用户列表

```http
GET /api/user/list?pageNum=1&pageSize=10&username=admin
```

**查询参数**:
- `pageNum`: 页码，从1开始
- `pageSize`: 每页大小，默认10
- `username`: 用户名（可选）
- `email`: 邮箱（可选）
- `status`: 状态（可选）

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "username": "admin",
        "email": "admin@example.com",
        "status": "ACTIVE",
        "createTime": "2023-12-01T10:00:00"
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

#### 创建用户

```http
POST /api/user
Content-Type: application/json
Authorization: Bearer your_token_here

{
  "username": "newuser",
  "email": "newuser@example.com", 
  "password": "password123",
  "realName": "张三",
  "phone": "13800138000"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 123
  }
}
```

#### 更新用户

```http
PUT /api/user/123
Content-Type: application/json
Authorization: Bearer your_token_here

{
  "email": "updated@example.com",
  "realName": "李四",
  "phone": "13900139000"
}
```

#### 删除用户

```http
DELETE /api/user/123
Authorization: Bearer your_token_here
```

### 3.2 系统配置API

#### 获取系统配置

```http
GET /api/system/config?configKey=system.name
```

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "configKey": "system.name",
    "configValue": "FastWeb系统",
    "configType": "system"
  }
}
```

#### 更新系统配置

```http
PUT /api/system/config
Content-Type: application/json
Authorization: Bearer your_token_here

{
  "configKey": "system.name",
  "configValue": "新系统名称",
  "remark": "系统名称配置"
}
```

### 3.3 文件上传API

#### 单文件上传

```http
POST /api/storage/upload
Content-Type: multipart/form-data
Authorization: Bearer your_token_here

file: (binary data)
bucketName: documents
```

**响应示例**:
```json
{
  "code": 200,
  "message": "上传成功",
  "data": {
    "fileName": "document.pdf",
    "fileUrl": "http://localhost:9000/documents/document.pdf",
    "fileSize": 1024000,
    "contentType": "application/pdf"
  }
}
```

#### 批量文件上传

```http
POST /api/storage/upload/batch
Content-Type: multipart/form-data
Authorization: Bearer your_token_here

files: (multiple binary data)
bucketName: images
```

#### 获取文件下载链接

```http
GET /api/storage/download/presigned?bucketName=documents&objectName=document.pdf&expiry=3600
Authorization: Bearer your_token_here
```

### 3.4 消息通知API

#### 发送邮件

```http
POST /api/message/email/send
Content-Type: application/json
Authorization: Bearer your_token_here

{
  "to": ["user@example.com"],
  "subject": "测试邮件",
  "content": "这是一封测试邮件",
  "contentType": "TEXT"
}
```

#### 发送短信

```http
POST /api/message/sms/send
Content-Type: application/json
Authorization: Bearer your_token_here

{
  "phoneNumbers": ["13800138000"],
  "templateCode": "SMS_001",
  "templateParams": {
    "code": "123456"
  }
}
```

### 3.5 监控API

#### 获取系统信息

```http
GET /api/monitor/system
Authorization: Bearer your_token_here
```

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "cpu": {
      "usage": 25.5,
      "cores": 8
    },
    "memory": {
      "total": 16777216,
      "used": 8388608,
      "usage": 50.0
    },
    "disk": {
      "total": 500000000,
      "used": 250000000,
      "usage": 50.0
    },
    "jvm": {
      "version": "17.0.1",
      "maxMemory": 1073741824,
      "totalMemory": 536870912,
      "freeMemory": 268435456
    }
  }
}
```

#### 获取应用健康状态

```http
GET /api/monitor/health
```

### 3.6 审计日志API

#### 查询审计日志

```http
GET /api/audit/logs?pageNum=1&pageSize=20&username=admin&startTime=2023-12-01&endTime=2023-12-31
Authorization: Bearer your_token_here
```

**查询参数**:
- `pageNum`: 页码
- `pageSize`: 每页大小
- `username`: 操作用户
- `operationType`: 操作类型
- `module`: 模块名称
- `startTime`: 开始时间
- `endTime`: 结束时间

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "logId": "audit-123456",
        "operationType": "CREATE",
        "module": "用户管理",
        "function": "创建用户",
        "description": "创建新用户",
        "result": "SUCCESS",
        "username": "admin",
        "clientIp": "192.168.1.100",
        "operationTime": "2023-12-01T14:30:00",
        "duration": 120
      }
    ],
    "total": 500,
    "current": 1,
    "pages": 25
  }
}
```

## 4. 分页查询

所有列表查询API都支持分页，使用统一的分页参数：

### 4.1 请求参数

```http
GET /api/resource?pageNum=1&pageSize=10&orderBy=createTime&isAsc=false
```

**参数说明**:
- `pageNum`: 页码，从1开始，默认1
- `pageSize`: 每页大小，默认10，最大100
- `orderBy`: 排序字段，默认按主键排序
- `isAsc`: 是否升序，默认false（降序）

### 4.2 响应格式

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [],        // 当前页数据
    "total": 100,        // 总记录数
    "size": 10,          // 每页大小
    "current": 1,        // 当前页码
    "pages": 10,         // 总页数
    "hasNext": true,     // 是否有下一页
    "hasPrevious": false // 是否有上一页
  }
}
```

## 5. 数据验证

### 5.1 请求参数验证

API会对请求参数进行验证，验证失败时返回400错误：

```json
{
  "code": 400,
  "message": "参数验证失败",
  "data": {
    "errors": [
      {
        "field": "username",
        "message": "用户名不能为空"
      },
      {
        "field": "email",
        "message": "邮箱格式不正确"
      }
    ]
  }
}
```

### 5.2 常见验证规则

| 验证注解 | 说明 | 示例 |
|----------|------|------|
| @NotNull | 不能为null | 任何对象 |
| @NotBlank | 不能为空字符串 | 用户名、邮箱 |
| @Size | 长度限制 | 密码长度6-20 |
| @Email | 邮箱格式 | user@example.com |
| @Pattern | 正则表达式 | 手机号格式 |
| @Min/@Max | 数值范围 | 年龄1-150 |

## 6. 错误处理

### 6.1 客户端错误 (4xx)

#### 400 Bad Request
```json
{
  "code": 400,
  "message": "请求参数错误",
  "data": {
    "field": "username",
    "value": "",
    "message": "用户名不能为空"
  }
}
```

#### 401 Unauthorized
```json
{
  "code": 401,
  "message": "未授权访问",
  "data": null
}
```

#### 403 Forbidden
```json
{
  "code": 403,
  "message": "权限不足",
  "data": {
    "requiredPermission": "user:create"
  }
}
```

#### 404 Not Found
```json
{
  "code": 404,
  "message": "资源不存在",
  "data": {
    "resource": "user",
    "id": 123
  }
}
```

### 6.2 服务器错误 (5xx)

#### 500 Internal Server Error
```json
{
  "code": 500,
  "message": "服务器内部错误",
  "data": {
    "traceId": "trace-123456"
  }
}
```

## 7. API调用示例

### 7.1 JavaScript (Fetch)

```javascript
// 登录获取Token
async function login(username, password) {
  const response = await fetch('/api/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      username,
      password
    })
  });
  
  const result = await response.json();
  if (result.code === 200) {
    localStorage.setItem('token', result.data.token);
    return result.data;
  } else {
    throw new Error(result.message);
  }
}

// 调用需要认证的API
async function getUsers(pageNum = 1, pageSize = 10) {
  const token = localStorage.getItem('token');
  const response = await fetch(`/api/user/list?pageNum=${pageNum}&pageSize=${pageSize}`, {
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  
  const result = await response.json();
  if (result.code === 200) {
    return result.data;
  } else {
    throw new Error(result.message);
  }
}
```

### 7.2 Java (Spring RestTemplate)

```java
@Service
public class FastWebApiClient {
    
    private final RestTemplate restTemplate;
    private final String baseUrl = "http://localhost:8080/api";
    
    public LoginResponse login(String username, String password) {
        LoginRequest request = new LoginRequest(username, password);
        
        ResponseEntity<ApiResult<LoginResponse>> response = restTemplate.postForEntity(
            baseUrl + "/auth/login",
            request,
            new ParameterizedTypeReference<ApiResult<LoginResponse>>() {}
        );
        
        ApiResult<LoginResponse> result = response.getBody();
        if (result.getCode() == 200) {
            return result.getData();
        } else {
            throw new RuntimeException(result.getMessage());
        }
    }
    
    public PageResult<User> getUsers(String token, int pageNum, int pageSize) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<?> entity = new HttpEntity<>(headers);
        
        String url = String.format("%s/user/list?pageNum=%d&pageSize=%d", 
                                 baseUrl, pageNum, pageSize);
        
        ResponseEntity<ApiResult<PageResult<User>>> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            entity,
            new ParameterizedTypeReference<ApiResult<PageResult<User>>>() {}
        );
        
        ApiResult<PageResult<User>> result = response.getBody();
        if (result.getCode() == 200) {
            return result.getData();
        } else {
            throw new RuntimeException(result.getMessage());
        }
    }
}
```

### 7.3 Python (requests)

```python
import requests
import json

class FastWebApiClient:
    def __init__(self, base_url="http://localhost:8080/api"):
        self.base_url = base_url
        self.token = None
    
    def login(self, username, password):
        url = f"{self.base_url}/auth/login"
        data = {
            "username": username,
            "password": password
        }
        
        response = requests.post(url, json=data)
        result = response.json()
        
        if result["code"] == 200:
            self.token = result["data"]["token"]
            return result["data"]
        else:
            raise Exception(result["message"])
    
    def get_users(self, page_num=1, page_size=10):
        url = f"{self.base_url}/user/list"
        params = {
            "pageNum": page_num,
            "pageSize": page_size
        }
        headers = {
            "Authorization": f"Bearer {self.token}"
        }
        
        response = requests.get(url, params=params, headers=headers)
        result = response.json()
        
        if result["code"] == 200:
            return result["data"]
        else:
            raise Exception(result["message"])

# 使用示例
client = FastWebApiClient()
login_result = client.login("admin", "admin123")
users = client.get_users(page_num=1, page_size=20)
```

## 8. API测试

### 8.1 使用Postman

1. **导入API文档**
   - 访问 `http://localhost:8080/v3/api-docs`
   - 将JSON导入到Postman

2. **设置环境变量**
   ```json
   {
     "baseUrl": "http://localhost:8080/api",
     "token": "{{your_token_here}}"
   }
   ```

3. **配置请求头**
   ```
   Content-Type: application/json
   Authorization: Bearer {{token}}
   ```

### 8.2 使用curl

```bash
# 登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 查询用户列表
curl -X GET "http://localhost:8080/api/user/list?pageNum=1&pageSize=10" \
  -H "Authorization: Bearer your_token_here"

# 创建用户
curl -X POST http://localhost:8080/api/user \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your_token_here" \
  -d '{"username":"newuser","email":"newuser@example.com","password":"password123"}'
```

---

以上是FastWeb API的详细使用说明，涵盖了所有主要功能模块的接口文档和使用示例。