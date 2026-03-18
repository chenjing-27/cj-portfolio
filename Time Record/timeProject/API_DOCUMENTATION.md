# 时间管理应用 API 文档

## 0. 安全访问说明

### 接口访问权限
- **公开接口**：以下接口无需认证即可访问
  - 根路径：`GET http://localhost:8080/api/`
  - 获取用户信息：`GET http://localhost:8080/api/user/{userId}`
  - 创建用户：`POST http://localhost:8080/api/user`
  - 用户登录：`POST http://localhost:8080/api/user/login`
  - 用户相关接口：所有以 `/api/user/` 开头的接口

- **认证接口**：除上述公开接口外，其他接口均需要认证后才能访问

## 1. 根路径接口

### 获取应用信息和API列表
- **请求方法**: GET
- **接口URL**: http://localhost:8080/api/
- **描述**: 获取应用程序基本信息和可用API端点列表
- **请求参数**: 无
- **响应示例**:
```json
{
  "success": true,
  "message": "时间管理应用API服务",
  "version": "1.0.0",
  "available_endpoints": {
    "用户信息": "/api/user/{userId}",
    "用户习惯列表": "/api/habit/user/{userId}",
    "用户目标列表": "/api/goal/user/{userId}"
  }
}
```

## 2. 用户接口

### 获取用户信息
- **请求方法**: GET
- **接口URL**: http://localhost:8080/api/user/{userId}
- **描述**: 根据用户ID获取用户信息
- **请求参数**: 
  - 路径参数: userId (用户ID)
- **响应示例**:
```json
{
  "success": true,
  "message": "获取用户信息成功",
  "data": {
    "id": 1,
    "userName": "固定用户",
    "userId": "fixed_user",
    "streakDays": 0,
    "completedHabits": 0,
    "activityLevel": 0,
    "createTime": "2025-12-09 08:28:00",
    "updateTime": "2025-12-09 08:28:00"
  }
}
```

### 创建用户
- **请求方法**: POST
- **接口URL**: http://localhost:8080/api/user
- **描述**: 创建新用户，需要提供唯一的userId（用户创建时输入，系统不再生成随机时光号）
- **请求体**:
```json
{
  "userName": "新用户",
  "userId": "new_user",
  "password": "123456"
}
```
- **注意**:
  - userId由用户创建时自行输入，系统会验证其唯一性
  - 如果输入的userId已存在，会返回错误信息
- **响应示例**:
```json
{
  "success": true,
  "message": "创建用户成功",
  "data": {
    "id": 2,
    "userName": "新用户",
    "userId": "new_user",
    "streakDays": 0,
    "completedHabits": 0,
    "activityLevel": 0,
    "createTime": "2025-12-09 09:00:00",
    "updateTime": "2025-12-09 09:00:00"
  }
}
```

### 更新用户
- **请求方法**: PUT
- **接口URL**: http://localhost:8080/api/user
- **描述**: 更新用户信息，不需要提供id，系统会通过userId自动查询用户
- **请求体**:
```json
{
  "userName": "更新后的用户",
  "userId": "fixed_user",
  "streakDays": 5,
  "completedHabits": 10,
  "activityLevel": 80
}
```
- **注意**:
  - 只需提供userId和需要更新的字段，id由系统自动查询
  - 如果需要更新密码，可以在请求体中添加password字段
  - 如果没有提供password字段，系统会保持原有密码不变
- **响应示例**:
```json
{
  "success": true,
  "message": "更新用户成功",
  "data": {
    "id": 1,
    "userName": "更新后的用户",
    "userId": "fixed_user",
    "streakDays": 5,
    "completedHabits": 10,
    "activityLevel": 80,
    "createTime": "2025-12-09 08:28:00",
    "updateTime": "2025-12-09 09:15:00"
  }
}
```

### 用户登录
- **请求方法**: POST
- **接口URL**: http://localhost:8080/api/user/login
- **描述**: 用户登录验证，需要账号密码
- **请求参数**: 
  - 查询参数: userId (用户ID), password (密码)
- **响应示例**:
```json
{
  "success": true,
  "message": "登录成功",
  "data": {
    "id": 1,
    "userName": "固定用户",
    "userId": "fixed_user",
    "streakDays": 0,
    "completedHabits": 0,
    "activityLevel": 0,
    "createTime": "2025-12-09 08:28:00",
    "updateTime": "2025-12-09 08:28:00"
  }
}
```
- **错误响应示例**:
```json
{
  "success": false,
  "message": "用户名或密码错误",
  "data": null
}
```

## 3. 习惯接口

### 获取用户习惯列表
- **请求方法**: GET
- **接口URL**: http://localhost:8080/api/habit/user/{userId}
- **描述**: 根据用户ID获取所有激活的习惯
- **请求参数**: 
  - 路径参数: userId (用户ID)
- **响应示例**:
```json
{
  "success": true,
  "message": "获取习惯列表成功",
  "data": [
    {
      "id": 1,
      "userId": "fixed_user",
      "habitName": "每日晨跑",
      "category": "健康",
      "streakDays": 0,
      "totalDays": 0,
      "isActive": true,
      "createTime": "2025-12-09 08:30:00",
      "updateTime": "2025-12-09 08:30:00"
    }
  ]
}
```

### 按分类获取用户习惯
- **请求方法**: GET
- **接口URL**: http://localhost:8080/api/habit/user/{userId}/category/{category}
- **描述**: 根据用户ID和分类获取习惯
- **请求参数**: 
  - 路径参数: userId (用户ID), category (习惯分类)
- **响应示例**:
```json
{
  "success": true,
  "message": "获取分类习惯成功",
  "data": [
    {
      "id": 1,
      "userId": "fixed_user",
      "habitName": "每日晨跑",
      "category": "健康",
      "streakDays": 0,
      "totalDays": 0,
      "isActive": true,
      "createTime": "2025-12-09 08:30:00",
      "updateTime": "2025-12-09 08:30:00"
    }
  ]
}
```

### 创建习惯
- **请求方法**: POST
- **接口URL**: http://localhost:8080/api/habit
- **描述**: 创建新习惯
- **请求体**:
```json
{
  "userId": "fixed_user",
  "habitName": "每日阅读",
  "category": "学习",
  "isActive": true
}
```
- **响应示例**:
```json
{
  "success": true,
  "message": "创建习惯成功",
  "data": {
    "id": 4,
    "userId": "fixed_user",
    "habitName": "每日阅读",
    "category": "学习",
    "streakDays": 0,
    "totalDays": 0,
    "isActive": true,
    "createTime": "2025-12-09 09:30:00",
    "updateTime": "2025-12-09 09:30:00"
  }
}
```

### 更新习惯
- **请求方法**: PUT
- **接口URL**: http://localhost:8080/api/habit
- **描述**: 更新习惯信息
- **请求体**:
```json
{
  "id": 1,
  "userId": "fixed_user",
  "habitName": "每日跑步",
  "category": "健康",
  "streakDays": 3,
  "totalDays": 5,
  "isActive": true
}
```
- **响应示例**:
```json
{
  "success": true,
  "message": "更新习惯成功",
  "data": {
    "id": 1,
    "userId": "fixed_user",
    "habitName": "每日跑步",
    "category": "运动",
    "streakDays": 3,
    "totalDays": 5,
    "isActive": true,
    "createTime": "2025-12-09 08:30:00",
    "updateTime": "2025-12-09 09:45:00"
  }
}
```

### 习惯打卡
- **请求方法**: POST
- **接口URL**: http://localhost:8080/api/habit/check-in
- **描述**: 习惯打卡，记录完成情况
- **请求参数**: 
  - 查询参数: userId (用户ID), habitId (习惯ID), durationHours (可选，持续时间小时，默认为0)
- **响应示例**:
```json
{
  "success": true,
  "message": "习惯打卡成功",
  "data": true
}
```

### 检查习惯今日是否打卡
- **请求方法**: GET
- **接口URL**: http://localhost:8080/api/habit/check-in/status
- **描述**: 检查指定习惯今日是否已打卡
- **请求参数**: 
  - 查询参数: userId (用户ID), habitId (习惯ID)
- **响应示例**:
```json
{
  "success": true,
  "message": "检查打卡状态成功",
  "data": true
}
```

## 4. 目标接口

### 获取用户目标列表
- **请求方法**: GET
- **接口URL**: http://localhost:8080/api/goal/user/{userId}
- **描述**: 根据用户ID获取所有激活的目标
- **请求参数**: 
  - 路径参数: userId (用户ID)
- **响应示例**:
```json
{
  "success": true,
  "message": "获取目标列表成功",
  "data": [
    {
      "id": 1,
      "userId": "fixed_user",
      "goalName": "月度阅读目标",
      "totalDays": 30,
      "completedDays": 0,
      "totalHours": 30.0,
      "progress": 0.0,
      "isActive": true,
      "createTime": "2025-12-09 08:35:00",
      "updateTime": "2025-12-09 08:35:00"
    }
  ]
}
```

### 创建目标
- **请求方法**: POST
- **接口URL**: http://localhost:8080/api/goal
- **描述**: 创建新目标
- **请求体**:
```json
{
  "userId": "fixed_user",
  "goalName": "学习编程",
  "totalDays": 180,
  "completedDays": 0,
  "totalHours": 360.0,
  "progress": 0.0,
  "isActive": true
}
```
- **响应示例**:
```json
{
  "success": true,
  "message": "创建目标成功",
  "data": {
    "id": 4,
    "userId": "fixed_user",
    "goalName": "学习编程",
    "totalDays": 180,
    "completedDays": 0,
    "totalHours": 360.0,
    "progress": 0.0,
    "isActive": true,
    "createTime": "2025-12-09 10:00:00",
    "updateTime": "2025-12-09 10:00:00"
  }
}
```

### 更新目标
- **请求方法**: PUT
- **接口URL**: http://localhost:8080/api/goal
- **描述**: 更新目标信息
- **请求体**:
```json
{
  "id": 1,
  "userId": "fixed_user",
  "goalName": "月度阅读目标",
  "totalDays": 30,
  "completedDays": 5,
  "totalHours": 10.0,
  "progress": 16.67,
  "isActive": true
}
```
- **响应示例**:
```json
{
  "success": true,
  "message": "更新目标成功",
  "data": {
    "id": 1,
    "userId": "fixed_user",
    "goalName": "月度阅读目标",
    "totalDays": 30,
    "completedDays": 5,
    "totalHours": 10.0,
    "progress": 16.67,
    "isActive": true,
    "createTime": "2025-12-09 08:35:00",
    "updateTime": "2025-12-09 10:15:00"
  }
}
```

### 目标打卡
- **请求方法**: POST
- **接口URL**: http://localhost:8080/api/goal/check-in
- **描述**: 目标打卡，记录完成情况
- **请求参数**: 
  - 查询参数: userId (用户ID), goalId (目标ID), durationHours (可选，持续时间小时，默认为0)
- **响应示例**:
```json
{
  "success": true,
  "message": "目标打卡成功",
  "data": true
}
```

### 检查目标今日是否打卡
- **请求方法**: GET
- **接口URL**: http://localhost:8080/api/goal/check-in/status
- **描述**: 检查指定目标今日是否已打卡
- **请求参数**: 
  - 查询参数: userId (用户ID), goalId (目标ID)
- **响应示例**:
```json
{
  "success": true,
  "message": "检查打卡状态成功",
  "data": true
}
```

### 获取目标总时长
- **请求方法**: GET
- **接口URL**: http://localhost:8080/api/goal/duration
- **描述**: 获取指定目标的总打卡时长
- **请求参数**: 
  - 查询参数: userId (用户ID), goalId (目标ID)
- **响应示例**:
```json
{
  "success": true,
  "message": "获取总时长成功",
  "data": 15.5
}
```

## 5. 通用响应格式

所有API接口都遵循统一的响应格式：

```json
{
  "success": true/false,
  "message": "操作结果描述",
  "data": "响应数据(可能是对象、数组或基本类型)"
}
```

- **success**: 表示操作是否成功
- **message**: 操作结果的描述信息
- **data**: 响应的具体数据内容

## 6. 错误处理

当API请求失败时，返回的响应格式如下：

```json
{
  "success": false,
  "message": "错误描述信息",
  "data": null
}
```

常见的错误码包括：
- 404: 资源不存在
- 500: 服务器内部错误
- 400: 请求参数错误
- 401: 未授权访问

## 7. Postman 导入

您可以使用 Postman 导入功能导入上述API。建议按照不同功能模块（用户、习惯、目标）创建不同的请求集合，便于管理和使用。
