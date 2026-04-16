```markdown
# CommunityDemo 社区物业管理系统

基于 **Spring Boot + Vue 3** 的前后端分离社区物业管理平台，涵盖楼宇管理、房屋管理、业主管理、费用管理、投诉处理、通知公告等核心物业业务场景。

---

## 🏗 项目结构

```
communityDemo/
├── community/                  # 后端 — Spring Boot 项目
│   ├── src/main/java/com/community/
│   │   ├── common/             # 通用工具类 & 统一响应封装
│   │   ├── config/             # 配置类（Redis、WebSocket、CORS 等）
│   │   ├── controller/         # REST API 控制器
│   │   ├── dto/                # 数据传输对象
│   │   ├── entity/             # 数据库实体类
│   │   ├── enums/              # 枚举类型
│   │   ├── mapper/             # MyBatis-Plus Mapper 接口
│   │   ├── service/            # 业务逻辑接口 & 实现
│   │   ├── utils/              # 工具类
│   │   ├── vo/                 # 视图对象
│   │   └── websocket/          # WebSocket 处理器
│   └── src/main/resources/
│       ├── application.yml     # 后端配置
│       └── mapper/             # MyBatis XML 映射文件
│
├── community-VUE/              # 前端 — Vue 3 项目
│   ├── src/
│   │   ├── api/                # API 请求封装（Axios）
│   │   ├── assets/             # 静态资源
│   │   ├── components/         # 公共组件
│   │   ├── router/             # 路由配置（含权限守卫）
│   │   ├── stores/             # Pinia 状态管理
│   │   ├── utils/              # 工具函数
│   │   ├── views/              # 页面视图
│   │   ├── App.vue             # 根组件
│   │   └── main.ts             # 入口文件
│   └── vite.config.ts          # Vite 构建配置
│
├── community_property.sql      # 数据库初始化脚本
└── README.md
```

---

## ✨ 功能模块

### 双角色体系

| 角色 | 说明 |
|------|------|
| **管理员 (admin)** | 物业管理端，负责系统全面管理 |
| **业主 (owner)** | 业主用户端，查看个人信息与物业相关服务 |

### 业务功能

| 模块 | 路径前缀 | 说明 |
|------|---------|------|
| 🏢 楼宇管理 | `/building` | 楼栋信息的增删改查 |
| 🏠 房屋管理 | `/house` | 房间/单元管理，关联楼宇与业主 |
| 👤 业主管理 | `/owner` | 业主信息登记与维护 |
| 💰 费用类型 | `/feeType` | 物业费、水费、电费等计费规则配置 |
| 🧾 账单管理 | `/bill` | 业主账单生成、缴费跟踪 |
| 📢 公告管理 | `/notice` | 物业公告发布，支持置顶 |
| 📬 通知管理 | `/notification` | 站内通知推送（支持 WebSocket 实时推送） |
| 📋 通知模板 | `/notification-template` | 通知内容模板管理（预置停水、缴费、投诉等模板） |
| 📝 投诉管理 | `/complaint` | 业主投诉提交与处理流程 |
| ⭐ 投诉评价 | `/complaintEvaluation` | 业主对投诉处理结果的评分 |
| 📊 数据看板 | `/dashboard` | 系统概览统计信息 |
| 🖼 文件管理 | `/file` | 图片/文件上传 |
| 🔐 验证码 | `/captcha` | 图形验证码生成 |
| 👥 用户管理 | `/user` | 系统用户账号管理（admin/owner） |

---

## 🛠 技术栈

### 后端

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.5.7 | 核心框架 |
| MyBatis-Plus | 3.5.5 | ORM 框架，简化数据访问 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | — | 缓存 & 会话管理 |
| WebSocket | — | 实时通知推送 |
| JWT (jjwt) | 0.11.5 | 用户认证与授权 |
| Hutool | 5.8.25 | Java 工具库 |
| Lombok | — | 减少样板代码 |
| Java | 17 | 运行环境 |

### 前端

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.5.x | 渐进式前端框架 |
| TypeScript | 5.9.x | 类型安全 |
| Vite | 7.1.x | 构建工具 |
| Element Plus | 2.5.x | UI 组件库 |
| Vue Router | 4.2.x | 路由管理（含权限守卫） |
| Pinia | 3.0.x | 状态管理 |
| Axios | 1.6.x | HTTP 请求 |

---

## 🚀 快速开始

### 环境要求

- **JDK** 17+
- **Node.js** 20.19+ 或 22.12+
- **MySQL** 8.0+
- **Redis** 6.0+

### 1. 初始化数据库


```bash
# 创建数据库
mysql -u root -p -e "CREATE DATABASE community_property DEFAULT CHARACTER SET utf8mb4;"

# 导入初始化脚本
mysql -u root -p community_property < community_property.sql
```

### 2. 启动后端


```bash
cd community

# 修改数据库连接配置
# 编辑 src/main/resources/application.yml 中的数据库地址、用户名、密码

# 启动（使用 Maven Wrapper，无需安装 Maven）
./mvnw spring-boot:run
```

后端默认运行在 **http://localhost:8080/api**

### 3. 启动前端


```bash
cd community-VUE

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端默认运行在 **http://localhost:5174**，API 请求自动代理至后端。

---

## ⚙️ 配置说明

### 后端配置 (`application.yml`)

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `server.port` | 8080 | 服务端口 |
| `server.servlet.context-path` | /api | 接口路径前缀 |
| 数据库连接 | localhost:3306 | MySQL 连接地址 |
| Redis 连接 | localhost:6379 | Redis 连接地址 |
| MyBatis-Plus 逻辑删除 | delete=1, not-delete=0 | 逻辑删除字段配置 |

### 前端配置 (`vite.config.ts`)

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| `server.port` | 5174 | 开发服务器端口 |
| 代理目标 | http://localhost:8080 | 后端 API 代理地址 |

---

## 📡 API 概览

所有接口以 `/api` 为前缀，主要模块：

```
POST   /api/user/login              # 用户登录
POST   /api/user/register           # 用户注册
GET    /api/dashboard               # 数据看板

# 管理类 CRUD 接口（以楼宇为例）
GET    /api/building/list            # 楼宇列表
POST   /api/building                # 新增楼宇
PUT    /api/building                # 更新楼宇
DELETE /api/building/{id}           # 删除楼宇

# 通知 & WebSocket
GET    /api/notification/list        # 通知列表
WS     /ws/notification             # WebSocket 实时推送
```

---

## 📐 数据库表结构

| 表名 | 说明 |
|------|------|
| `user` | 系统用户（管理员/业主账号） |
| `owner` | 业主详细信息 |
| `building` | 楼栋信息 |
| `house` | 房屋信息 |
| `fee_type` | 费用类型（物业费/水费/电费/停车费） |
| `bill` | 账单记录 |
| `notice` | 公告信息 |
| `notification` | 通知记录 |
| `notification_template` | 通知模板 |
| `complaint` | 投诉记录 |
| `complaint_evaluation` | 投诉评价 |

---

## 🤝 参与贡献

1. Fork 本仓库
2. 新建功能分支：`git checkout -b feat/xxx`
3. 提交变更：`git commit -m 'feat: add xxx'`
4. 推送分支：`git push origin feat/xxx`
5. 提交 Pull Request
```