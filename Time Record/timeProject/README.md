# 时光小记 - 习惯与目标管理系统

## 项目概述
时光小记是一个基于Spring Boot和MySQL的习惯与目标管理系统，帮助用户记录和追踪日常习惯的养成以及长期目标的进度。

## 功能特性

### 1. 用户管理
- 用户注册与信息管理
- 个人数据统计（坚持天数、习惯完成数、活跃度）

### 2. 习惯管理
- 创建和管理日常习惯
- 按分类查看习惯（健康、学习、工作、生活）
- 每日习惯打卡
- 连续打卡天数统计

### 3. 目标管理
- 创建和管理长期目标
- 目标进度可视化
- 每日目标打卡
- 累计时长统计

## 技术栈

- **后端框架**: Spring Boot 2.7.15
- **数据库**: MySQL 8.0+
- **ORM框架**: Spring Data JPA
- **构建工具**: Maven
- **编程语言**: Java 8

## 项目结构

```
timeProject/
├── src/
│   ├── main/
│   │   ├── java/com/timeproject/
│   │   │   ├── TimeProjectApplication.java    # 应用入口类
│   │   │   ├── entity/                        # 实体类
│   │   │   │   ├── User.java                 # 用户实体
│   │   │   │   ├── Habit.java                # 习惯实体
│   │   │   │   ├── Goal.java                 # 目标实体
│   │   │   │   └── CheckIn.java              # 打卡记录实体
│   │   │   ├── repository/                    # 数据访问层
│   │   │   │   ├── UserRepository.java       # 用户数据访问
│   │   │   │   ├── HabitRepository.java      # 习惯数据访问
│   │   │   │   ├── GoalRepository.java       # 目标数据访问
│   │   │   │   └── CheckInRepository.java    # 打卡数据访问
│   │   │   ├── service/                       # 业务逻辑层
│   │   │   │   ├── UserService.java          # 用户服务
│   │   │   │   ├── HabitService.java         # 习惯服务
│   │   │   │   └── GoalService.java          # 目标服务
│   │   │   └── controller/                    # 控制器层
│   │   │       ├── UserController.java       # 用户控制器
│   │   │       ├── HabitController.java      # 习惯控制器
│   │   │       └── GoalController.java       # 目标控制器
│   │   └── resources/
│   │       └── application.yml               # 应用配置文件
│   └── test/                                  # 测试目录
└── pom.xml                                     # Maven配置文件
```

## 数据库配置

系统使用MySQL数据库，默认配置如下：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/time?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
```

请确保：
1. MySQL服务已启动
2. 创建了名为`time`的数据库
3. 配置了正确的数据库用户名和密码

## 快速开始

### 1. 克隆项目

```bash
git clone <项目地址>
cd timeProject
```

### 2. 构建项目

```bash
mvn clean install
```

### 3. 运行应用

```bash
mvn spring-boot:run
```

或使用IDE运行`TimeProjectApplication.java`类

### 4. 访问API

应用启动后，API地址为：`http://localhost:8080/api`

## API接口

### 用户相关
- `GET /api/user/{userId}` - 获取用户信息
- `POST /api/user` - 创建用户
- `PUT /api/user` - 更新用户信息

### 习惯相关
- `GET /api/habit/user/{userId}` - 获取用户的所有习惯
- `GET /api/habit/user/{userId}/category/{category}` - 按分类获取习惯
- `POST /api/habit` - 创建习惯
- `PUT /api/habit` - 更新习惯
- `POST /api/habit/check-in` - 习惯打卡
- `GET /api/habit/check-in/status` - 检查今日是否已打卡

### 目标相关
- `GET /api/goal/user/{userId}` - 获取用户的所有目标
- `POST /api/goal` - 创建目标
- `PUT /api/goal` - 更新目标
- `POST /api/goal/check-in` - 目标打卡
- `GET /api/goal/check-in/status` - 检查今日是否已打卡
- `GET /api/goal/duration` - 获取目标累计时长

## 开发说明

### 代码规范
- 使用Lombok减少样板代码
- 遵循RESTful API设计规范
- 使用事务管理确保数据一致性

### 数据初始化
系统启动时，会自动创建所需的数据库表结构。

## 注意事项

1. 请确保MySQL数据库版本为8.0或以上
2. 首次运行时，数据库会自动创建表结构
3. 建议定期备份数据库

## 许可证

MIT License