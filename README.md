# 宠物寄养管理系统

基于 SSM (Spring + SpringMVC + MyBatis) 框架构建的宠物寄养管理系统，前端使用 Vue 3 + Element Plus。

## 快速启动

```bash
# 构建并启动所有服务
docker-compose up --build -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

## 服务地址

| 服务     | 端口 | 地址                  |
| -------- | ---- | --------------------- |
| 前端     | 8081 | http://localhost:8081 |
| 后端 API | 8080 | http://localhost:8080 |
| MySQL    | 3306 | localhost:3306        |

## 测试账号

| 角色     | 用户名   | 密码     |
| -------- | -------- | -------- |
| 管理员   | admin    | admin123 |
| 普通用户 | testuser | user123  |

## 手动启动

1. **数据库初始化**

```bash
mysql -u root -p < backend/src/main/resources/db/schema.sql
```

2. **后端启动**

```bash
cd backend
mvn clean package -DskipTests
# 部署 target/pet-foster.war 到 Tomcat
```

3. **前端启动**

```bash
cd frontend-admin
npm install
npm run dev
```

## 功能模块

- **用户管理**: 注册、登录、信息维护、权限控制
- **宠物管理**: 添加、编辑、删除宠物信息
- **房间管理**: 房间信息维护、状态管理 (管理员)
- **服务项目**: 服务项目的增删改查 (管理员)
- **寄养订单**: 创建订单、状态流转、订单查询
- **日常记录**: 宠物寄养期间的日常状态记录

## 技术栈

- **后端**: Spring + SpringMVC + MyBatis
- **前端**: Vue 3 + Element Plus + Pinia
- **数据库**: MySQL 8.0
- **部署**: Docker + Tomcat + Nginx

## 项目结构

```
├── backend/                    # 后端项目
│   ├── src/main/java/com/petfoster/
│   │   ├── annotation/        # 自定义注解 (@Log, @RequireAdmin)
│   │   ├── aspect/            # AOP 切面 (日志记录、敏感信息脱敏)
│   │   ├── controller/        # 控制器
│   │   ├── interceptor/       # 拦截器 (认证、权限)
│   │   ├── service/           # 服务层
│   │   └── mapper/            # MyBatis Mapper
│   └── src/main/resources/
│       ├── db/schema.sql      # 数据库脚本
│       └── mapper/            # MyBatis XML
├── frontend-admin/            # 前端项目
│   └── src/
│       ├── views/             # 页面组件
│       ├── api/               # API 接口
│       └── store/             # Pinia 状态管理
└── docker-compose.yml         # Docker 编排
```
