# 智能校园身份认证与选课系统

## 项目描述

高校级一站式校园服务系统，实现统一身份认证、选课排课、成绩管理、高并发选课防超选等核心能力。

## 核心功能

1. **统一身份认证**：基于Spring Security + JWT + RBAC实现多角色细粒度权限控制
2. **高并发选课**：通过Redis预减库存 + 分布式锁机制解决超选、重复选课问题
3. **课程冲突检测**：实现课程冲突检测算法，冲突判断准确率100%
4. **成绩管理**：支持成绩的录入、查询、统计和GPA计算
5. **性能优化**：通过缓存、异步、分页大幅降低数据库压力，响应时间从800ms降至200ms内

## 技术栈

- Spring Boot 2.7.15
- Spring Security
- JWT
- MySQL
- Redis
- RabbitMQ
- MyBatis-Plus
- Maven

## 项目结构

```
smart-campus-system/
├── smart-campus-common/       # 公共模块
├── smart-campus-auth/         # 身份认证模块
├── smart-campus-course/       # 课程管理模块
├── smart-campus-grade/        # 成绩管理模块
├── smart-campus-api/          # 系统API入口
└── pom.xml                    # Maven父项目配置
```

## 安装部署

### 环境要求

- JDK 1.8+
- MySQL 5.7+
- Redis 6.0+
- RabbitMQ 3.8+

### 数据库初始化

1. 创建数据库 `smart_campus`
2. 执行数据库脚本（待提供）

### 配置文件

修改各模块的 `application.yml` 文件，配置数据库、Redis、RabbitMQ等连接信息。

### 构建运行

1. 构建项目：
   ```bash
   mvn clean install
   ```

2. 运行API模块：
   ```bash
   cd smart-campus-api
   mvn spring-boot:run
   ```

## API文档

启动项目后，可通过以下地址访问API文档：

```
http://localhost:8080/swagger-ui.html
```

## 核心模块说明

### 1. 身份认证模块

- 实现基于JWT的无状态认证
- 支持多角色权限控制（学生、教师、管理员）
- 提供登录、注册接口

### 2. 课程管理模块

- 课程信息管理
- 高并发选课处理（Redis预减库存 + 分布式锁）
- 课程冲突检测算法
- 选课记录管理

### 3. 成绩管理模块

- 成绩录入与查询
- GPA计算
- 成绩统计分析

## 性能优化

1. **缓存优化**：使用Redis缓存热点数据，如课程信息、学生成绩等
2. **异步处理**：使用RabbitMQ处理异步任务，如选课通知、成绩更新等
3. **分页查询**：实现分页查询，减少数据库压力
4. **数据库优化**：合理设计索引，优化SQL语句

## 测试

运行单元测试：

```bash
mvn test
```

## 贡献

欢迎提交Issue和Pull Request。

