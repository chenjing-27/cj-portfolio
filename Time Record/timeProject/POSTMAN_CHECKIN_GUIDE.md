# Postman习惯打卡接口使用指南

## 问题分析
从您提供的Postman截图中可以看到，您将查询参数（userId、habitId、durationHours）错误地添加到了**Headers**标签页中，而这些参数应该作为**URL查询参数**传递。

## 正确的Postman设置步骤

### 1. 设置请求基本信息
- **请求方法**: POST
- **URL**: `http://localhost:8080/api/habit/check-in`

### 2. 在Params标签页中添加查询参数
请按照以下步骤添加查询参数（不要在Headers中添加）：

| 参数名 | 类型 | 值 | 描述 |
|-------|------|-----|------|
| userId | string | fixed_user | 用户ID |
| habitId | long | 1 | 习惯ID |
| durationHours | double | 1.5 | 可选，持续时间（小时） |

### 3. 发送请求
点击"Send"按钮发送请求，您应该会收到成功的响应。

## 完整URL示例
如果您喜欢直接在URL中添加参数，可以使用以下格式：
```
http://localhost:8080/api/habit/check-in?userId=fixed_user&habitId=1&durationHours=1.5
```

## 常见错误及解决方法

### 错误1：500错误 - Required request parameter 'userId' for method parameter type String is not present
**原因**: URL中没有包含userId参数，或者参数名拼写错误（如userld）
**解决**: 在Params标签页中正确添加userId参数

### 错误2：400错误 - 该习惯不属于当前用户
**原因**: habitId不属于指定的userId
**解决**: 使用属于当前userId的有效habitId

### 错误3：400错误 - 今日已经打卡
**原因**: 该用户今天已经为这个习惯打过分了
**解决**: 每个习惯每天只能打卡一次

## 响应示例

### 成功响应
```json
{
  "success": true,
  "message": "习惯打卡成功",
  "data": true
}
```

### 失败响应
```json
{
  "success": false,
  "message": "今日已经打卡",
  "status": 400
}
```

## 代码确认
从后端代码中可以确认，习惯打卡接口的参数定义如下：

```java
@PostMapping("/check-in")
public ResponseEntity<Response<Boolean>> checkInHabit(
    @RequestParam String userId,
    @RequestParam Long habitId,
    @RequestParam(required = false, defaultValue = "0") Double durationHours) {
    // 实现逻辑
}
```

所有参数都使用`@RequestParam`注解，表明它们应该作为URL查询参数传递。