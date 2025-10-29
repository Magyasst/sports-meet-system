# 校运会管理系统后端

这是一个基于Spring Boot的校运会管理系统后端，提供用户管理、运动项目管理和报名管理等功能。

## 技术栈

- Spring Boot 3.2.0
- MyBatis 3.0.3
- MySQL 8.0
- Lombok
- JWT

## 项目结构

```
sports-meet-backend/
├── src/
│   ├── main/
│   │   ├── java/com/sportsmeet/
│   │   │   ├── controller/     # 控制器层
│   │   │   ├── service/        # 服务层接口
│   │   │   ├── service/impl/   # 服务层实现
│   │   │   ├── mapper/         # Mapper接口
│   │   │   ├── entity/         # 实体类
│   │   │   └── SportsMeetApplication.java  # 主启动类
│   │   └── resources/
│   │       ├── mapper/         # Mapper XML文件
│   │       ├── application.yml  # 主配置文件
│   │       ├── application-dev.yml  # 开发环境配置
│   │       └── schema.sql      # 数据库脚本
├── pom.xml                     # Maven配置
└── README.md                   # 项目说明
```

## 功能模块

1. **用户管理**
   - 用户登录
   - 用户查询
   - 用户注册
   - 用户更新
   - 用户删除
   - 按角色查询用户

2. **运动项目管理**
   - 查询所有项目
   - 按ID查询项目
   - 添加项目
   - 更新项目
   - 删除项目
   - 按类型查询项目

3. **报名管理**
   - 查询所有报名
   - 按ID查询报名
   - 按学生ID查询报名
   - 按项目ID查询报名
   - 报名项目
   - 更新报名
   - 删除报名
   - 查询报名详情

## 数据库设计

系统包含三个主要表：

1. **user** - 用户表
   - id: 主键
   - username: 用户名
   - password: 密码
   - role: 角色(ADMIN, TEACHER, STUDENT)
   - real_name: 真实姓名
   - class_name: 班级
   - phone: 电话
   - status: 状态
   - create_time: 创建时间
   - update_time: 更新时间

2. **sport** - 运动项目表
   - id: 主键
   - name: 项目名称
   - type: 类型(田赛, 径赛)
   - gender: 性别(男子, 女子)
   - max_participants: 最大参赛人数
   - description: 描述
   - start_time: 开始时间
   - end_time: 结束时间
   - status: 状态

3. **registration** - 报名表
   - id: 主键
   - student_id: 学生ID
   - sport_id: 项目ID
   - status: 状态(PENDING, APPROVED, REJECTED)
   - result: 成绩
   - score: 得分
   - ranking: 排名
   - register_time: 报名时间
   - update_time: 更新时间

## 接口文档

### 用户管理接口

- `POST /api/users/login` - 用户登录
- `GET /api/users` - 获取所有用户
- `GET /api/users/{id}` - 根据ID获取用户
- `POST /api/users` - 注册用户
- `PUT /api/users` - 更新用户
- `DELETE /api/users/{id}` - 删除用户
- `GET /api/users/role/{role}` - 根据角色获取用户

### 运动项目接口

- `GET /api/sports` - 获取所有项目
- `GET /api/sports/{id}` - 根据ID获取项目
- `POST /api/sports` - 添加项目
- `PUT /api/sports` - 更新项目
- `DELETE /api/sports/{id}` - 删除项目
- `GET /api/sports/type/{type}` - 根据类型获取项目

### 报名管理接口

- `GET /api/registrations` - 获取所有报名
- `GET /api/registrations/details` - 获取报名详情
- `GET /api/registrations/{id}` - 根据ID获取报名
- `GET /api/registrations/student/{studentId}` - 根据学生ID获取报名
- `GET /api/registrations/sport/{sportId}` - 根据项目ID获取报名
- `POST /api/registrations` - 报名项目
- `PUT /api/registrations` - 更新报名
- `DELETE /api/registrations/{id}` - 删除报名

## 快速开始

1. 克隆项目
2. 创建数据库 `sports_meet`
3. 执行 `schema.sql` 文件创建表结构和初始数据
4. 修改 `application-dev.yml` 中的数据库配置
5. 运行 `SportsMeetApplication.java` 启动项目

## 初始数据

系统默认创建以下用户：

- 管理员: username=admin, password=admin123
- 教师: username=teacher1, password=teacher123
- 学生: username=student1, password=student123
- 学生: username=student2, password=student123

系统默认创建以下运动项目：

- 100米短跑
- 跳高
- 800米长跑
- 铅球
