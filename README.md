# 📚 图书管理系统 (Library Management System)

基于 **Spring Cloud Alibaba 微服务架构** 的图书管理系统，支持图书借阅、归还、检索与管理，前后端分离，Docker 一键部署。

---

## 🏗️ 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| **前端** | Vue 3 + Element Plus + Axios | SPA 单页应用，响应式布局 |
| **后端框架** | Spring Boot 2.7 + Spring Cloud Alibaba 2021 | 微服务核心框架 |
| **API 网关** | Spring Cloud Gateway | 统一入口、路由转发、鉴权过滤 |
| **注册 & 配置** | Nacos 2.x | 服务注册发现 + 统一配置管理 |
| **远程调用** | OpenFeign + LoadBalancer | 声明式 HTTP 客户端 + 负载均衡 |
| **熔断降级** | Sentinel | 流量控制、熔断降级、系统负载保护 |
| **分布式事务** | Seata (AT 模式) | 跨服务数据一致性（借书场景） |
| **数据库** | MySQL 8.0（每服务独立数据库） | 持久化存储 |
| **缓存** | Redis 7 | 会话管理 & 热点数据缓存 |
| **认证** | Spring Security + JWT | 无状态鉴权，网关层统一校验 |
| **ORM** | MyBatis-Plus | 简化 CRUD |
| **部署** | Docker + Docker Compose | 一键部署所有服务 |

---

## 🧩 微服务架构图

```mermaid
graph TB
    subgraph 客户端
        Browser["🌐 浏览器 (Vue 3)"]
    end

    subgraph 网关层
        Gateway["🚪 Gateway 网关<br/>Spring Cloud Gateway<br/>统一鉴权 · 路由转发 · 限流"]
    end

    subgraph 基础设施
        Nacos["📋 Nacos<br/>注册中心 & 配置中心"]
        Sentinel["🛡️ Sentinel<br/>熔断降级 & 流量控制"]
        Seata["🔒 Seata<br/>分布式事务协调"]
    end

    subgraph 业务微服务
        Auth["🔑 auth-service<br/>认证授权服务"]
        Book["📖 book-service<br/>图书管理服务"]
        Borrow["📚 borrow-service<br/>借阅管理服务"]
        Notice["📢 notice-service<br/>公告服务"]
        Stats["📊 statistics-service<br/>数据统计服务"]
    end

    subgraph 数据层
        MySQL_Auth[("MySQL<br/>auth_db")]
        MySQL_Book[("MySQL<br/>book_db")]
        MySQL_Borrow[("MySQL<br/>borrow_db")]
        MySQL_Notice[("MySQL<br/>notice_db")]
        MySQL_Stats[("MySQL<br/>stats_db")]
        Redis[("Redis<br/>缓存/会话")]
    end

    Browser -->|"HTTP"| Gateway
    Gateway -->|"路由转发"| Auth
    Gateway -->|"路由转发"| Book
    Gateway -->|"路由转发"| Borrow
    Gateway -->|"路由转发"| Notice
    Gateway -->|"路由转发"| Stats
    
    Auth --> Nacos
    Book --> Nacos
    Borrow --> Nacos
    Notice --> Nacos
    Stats --> Nacos
    
    Borrow -.->|"OpenFeign<br/>查图书信息"| Book
    Borrow -.->|"Seata 分布式事务"| Seata
    Stats -.->|"OpenFeign<br/>聚合数据"| Borrow
    Stats -.->|"OpenFeign"| Book
    
    Auth --> MySQL_Auth
    Book --> MySQL_Book
    Borrow --> MySQL_Borrow
    Notice --> MySQL_Notice
    Stats --> MySQL_Stats
    
    Auth --> Redis
    Gateway --> Redis

    style Gateway fill:#7c3aed,color:#fff
    style Nacos fill:#2563eb,color:#fff
    style Seata fill:#dc2626,color:#fff
    style Sentinel fill:#f59e0b,color:#fff
```

---

## 🎯 功能模块 & 服务划分

| 微服务 | 端口 | 功能 |
|--------|------|------|
| **gateway** | `8080` | API 网关：统一入口、JWT 鉴权、路由转发、CORS、限流 |
| **auth-service** | `8081` | 用户注册/登录、JWT 签发、角色权限管理、用户信息 |
| **book-service** | `8082` | 图书 CRUD、分类管理、库存管理、图书检索 |
| **borrow-service** | `8083` | 借书、还书、续借、借阅记录、逾期检测 |
| **notice-service** | `8084` | 公告发布、公告列表、公告详情 |
| **statistics-service** | `8085` | 借阅排行、读者活跃度（通过 Feign 聚合数据） |

### 服务调用关系

| 调用方 | 被调用方 | 场景 | 事务 |
|--------|----------|------|------|
| borrow-service | book-service | 借书时查询图书信息、扣减库存 | ✅ Seata AT |
| borrow-service | auth-service | 借书时校验用户状态 | ❌ |
| statistics-service | borrow-service | 获取借阅数据 | ❌ |
| statistics-service | book-service | 获取图书数据 | ❌ |
| gateway | auth-service | 转发请求前校验 JWT | ❌ |

---

## 📁 项目结构

```
Library-Management-System/
├── client/                              # 前端项目 (Vue 3)
│   ├── public/
│   ├── src/
│   │   ├── api/                         # API 请求封装
│   │   ├── assets/                      # 静态资源
│   │   ├── components/                  # 公共组件
│   │   ├── router/                      # 路由配置
│   │   ├── store/                       # Pinia 状态管理
│   │   ├── views/                       # 页面视图
│   │   │   ├── Login.vue
│   │   │   ├── Register.vue
│   │   │   ├── Home.vue
│   │   │   ├── BookList.vue
│   │   │   ├── BookDetail.vue
│   │   │   ├── BorrowManage.vue
│   │   │   ├── UserCenter.vue
│   │   │   └── admin/
│   │   │       ├── Dashboard.vue
│   │   │       ├── BookManage.vue
│   │   │       ├── UserManage.vue
│   │   │       └── NoticeManage.vue
│   │   ├── utils/
│   │   ├── App.vue
│   │   └── main.js
│   ├── package.json
│   ├── vite.config.js
│   └── Dockerfile
│
├── gateway/                             # API 网关 (Spring Cloud Gateway)
│   ├── src/main/java/com/library/gateway/
│   │   ├── GatewayApplication.java
│   │   ├── config/                      # 网关路由配置、CORS 配置
│   │   └── filter/                      # JWT 鉴权全局过滤器
│   ├── src/main/resources/
│   │   ├── application.yml              # 路由规则、Nacos 配置
│   │   └── bootstrap.yml                # Nacos 配置中心地址
│   ├── pom.xml
│   └── Dockerfile
│
├── auth-service/                        # 认证授权服务
│   ├── src/main/java/com/library/auth/
│   │   ├── AuthApplication.java
│   │   ├── controller/
│   │   │   └── AuthController.java      # 登录/注册/用户信息
│   │   ├── service/
│   │   │   └── AuthService.java
│   │   ├── mapper/
│   │   │   └── UserMapper.java
│   │   ├── entity/
│   │   │   └── User.java
│   │   ├── dto/
│   │   ├── config/                      # Security 配置
│   │   └── utils/                       # JWT 工具类
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── bootstrap.yml
│   ├── sql/
│   │   └── init.sql                     # auth_db 建表语句
│   ├── pom.xml
│   └── Dockerfile
│
├── book-service/                        # 图书管理服务
│   ├── src/main/java/com/library/book/
│   │   ├── BookApplication.java
│   │   ├── controller/
│   │   ├── service/
│   │   ├── mapper/
│   │   ├── entity/                      # Book.java, Category.java
│   │   └── dto/
│   ├── src/main/resources/
│   ├── sql/
│   │   └── init.sql                     # book_db 建表语句
│   ├── pom.xml
│   └── Dockerfile
│
├── borrow-service/                      # 借阅管理服务
│   ├── src/main/java/com/library/borrow/
│   │   ├── BorrowApplication.java
│   │   ├── controller/
│   │   ├── service/
│   │   ├── mapper/
│   │   ├── entity/                      # Borrow.java
│   │   ├── dto/
│   │   └── feign/                       # Feign 客户端
│   │       ├── BookFeignClient.java     # 调用 book-service
│   │       └── AuthFeignClient.java     # 调用 auth-service
│   ├── src/main/resources/
│   ├── sql/
│   │   └── init.sql                     # borrow_db 建表语句
│   ├── pom.xml
│   └── Dockerfile
│
├── notice-service/                      # 公告服务
│   ├── src/main/java/com/library/notice/
│   │   ├── NoticeApplication.java
│   │   ├── controller/
│   │   ├── service/
│   │   ├── mapper/
│   │   ├── entity/                      # Notice.java
│   │   └── dto/
│   ├── src/main/resources/
│   ├── sql/
│   │   └── init.sql                     # notice_db 建表语句
│   ├── pom.xml
│   └── Dockerfile
│
├── statistics-service/                  # 数据统计服务
│   ├── src/main/java/com/library/stats/
│   │   ├── StatsApplication.java
│   │   ├── controller/
│   │   ├── service/
│   │   ├── feign/                       # Feign 客户端
│   │   │   ├── BorrowFeignClient.java
│   │   │   └── BookFeignClient.java
│   │   └── dto/
│   ├── src/main/resources/
│   ├── sql/
│   │   └── init.sql                     # stats_db 建表语句
│   ├── pom.xml
│   └── Dockerfile
│
├── common/                              # 公共模块 (被所有服务依赖)
│   ├── src/main/java/com/library/common/
│   │   ├── Result.java                  # 统一响应体
│   │   ├── PageResult.java              # 分页响应
│   │   ├── exception/                   # 全局异常处理
│   │   └── constant/                    # 常量定义
│   └── pom.xml
│
├── sql/                                 # 全局数据库初始化
│   └── init-all.sql                     # 统一建库建表脚本
│
├── docker-compose.yml                   # 一键部署编排
└── README.md
```

---

## 🗄️ 数据库设计（每服务独立库）

```mermaid
erDiagram
    User ||--o{ Borrow_Record : "借阅"
    Book ||--o{ Borrow_Record : "被借阅"
    Book }o--|| Category : "属于"
    User ||--o{ Notice : "发布"
    
    User {
        bigint id PK "用户ID"
        varchar username UK "用户名"
        varchar password "密码(BCrypt加密)"
        varchar role "角色(ADMIN/READER)"
        tinyint status "0禁用 1正常"
    }
    
    Book {
        bigint id PK "图书ID"
        varchar isbn UK "ISBN"
        varchar title "书名"
        varchar author "作者"
        int category_id FK "分类ID"
        int stock "当前库存"
        int total "总数量"
    }
    
    Category {
        int id PK "分类ID"
        varchar name UK "分类名称"
    }
    
    Borrow_Record {
        bigint id PK "借阅ID"
        bigint user_id FK "用户ID"
        bigint book_id FK "图书ID"
        datetime borrow_time "借阅时间"
        datetime due_time "应还时间"
        datetime return_time "归还时间"
        tinyint status "0借阅中 1已归还 2逾期"
    }
    
    Notice {
        bigint id PK "公告ID"
        varchar title "标题"
        text content "内容"
        bigint publisher_id "发布者"
        datetime create_time "发布时间"
    }
```

### 数据库-服务对应表

| 数据库 | 所属服务 | 核心表 |
|--------|----------|--------|
| `auth_db` | auth-service | `user` |
| `book_db` | book-service | `book`, `category` |
| `borrow_db` | borrow-service | `borrow_record` |
| `notice_db` | notice-service | `notice` |
| `stats_db` | statistics-service | 统计结果缓存表 |

---

## 🔌 API 接口（均通过 Gateway 8080 访问）

| 模块 | 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|------|
| **认证** | POST | `/api/auth/login` | 登录 | 公开 |
| **认证** | POST | `/api/auth/register` | 注册 | 公开 |
| **用户** | GET | `/api/auth/users/me` | 当前用户信息 | JWT |
| **用户** | GET | `/api/auth/users` | 用户列表 | 管理员 |
| **图书** | GET | `/api/books` | 图书搜索+分页 | JWT |
| **图书** | GET | `/api/books/{id}` | 图书详情 | JWT |
| **图书** | POST | `/api/books` | 新增图书 | 管理员 |
| **图书** | PUT | `/api/books/{id}` | 编辑图书 | 管理员 |
| **图书** | DELETE | `/api/books/{id}` | 删除图书 | 管理员 |
| **图书** | POST | `/api/categories` | 新增分类 | 管理员 |
| **借阅** | POST | `/api/borrows` | 借书 🔒 | JWT |
| **借阅** | PUT | `/api/borrows/{id}/return` | 还书 | JWT |
| **借阅** | PUT | `/api/borrows/{id}/renew` | 续借 | JWT |
| **借阅** | GET | `/api/borrows` | 我的借阅记录 | JWT |
| **借阅** | GET | `/api/borrows/all` | 全部借阅记录 | 管理员 |
| **公告** | GET | `/api/notices` | 公告列表 | 公开 |
| **公告** | POST | `/api/notices` | 发布公告 | 管理员 |
| **统计** | GET | `/api/stats/rank` | 借阅排行榜 | JWT |
| **统计** | GET | `/api/stats/active` | 读者活跃度 | 管理员 |

> 🔒 借书接口涉及分布式事务（扣库存 + 写借阅记录），使用 **Seata AT 模式**保证一致性。

---

## 🚀 快速开始

### 方式一：Docker Compose 一键部署（推荐）

> 无需安装 JDK / MySQL / Redis / Nacos，全部容器化。

```bash
# 1. 克隆项目
cd Library-Management-System

# 2. 编译前后端
cd server && mvn clean package -DskipTests && cd ..
cd client && npm install && npm run build && cd ..

# 3. 一键启动（10个容器）
docker-compose up -d --build

# 4. 访问
# 前端页面：http://localhost
# Nacos 控制台：http://localhost:8848/nacos  (账号: nacos / 密码: nacos)

# 5. 停止
docker-compose down                 # 保留数据
docker-compose down -v              # 清除所有数据（下次启动重新初始化）
```

> **默认管理员**：`admin` / `admin123`  
> **预置数据**：12 本图书（5 个分类）、3 条公告、无借阅记录

#### Docker 常用操作

```bash
# 更新前端后重新部署（后端未改动）
cd client && npm run build && cd ..
docker-compose build --no-cache client && docker-compose up -d client

# 更新后端后重新部署
cd server && mvn package -DskipTests && cd ..
docker-compose up -d --build

# 查看日志
docker logs library-auth
docker logs library-gateway
```

#### 注意

- 如果本机已运行 MySQL（3306），Docker 的 MySQL 映射到 **3307** 端口，避免冲突
- Clash/V2Ray 等代理工具会使 Docker 拉镜像失败，部署时建议关闭或配置 TUN 模式

---

### 方式二：本地开发（有 JDK + MySQL + Node.js）

**前提**：MySQL 已运行，数据库 `auth_db` / `book_db` / `borrow_db` / `notice_db` 已建表

```bash
# 1. 后端
cd server
mvn clean package -DskipTests
start java -jar gateway/target/gateway-1.0.0.jar
start java -jar auth-service/target/auth-service-1.0.0.jar
start java -jar book-service/target/book-service-1.0.0.jar
start java -jar borrow-service/target/borrow-service-1.0.0.jar
start java -jar notice-service/target/notice-service-1.0.0.jar
start java -jar statistics-service/target/statistics-service-1.0.0.jar

# 2. 前端
cd ../client
npm install
npm run dev

# 3. 访问 http://localhost:5173
```

> 也可双击项目根目录的 `start-backend.bat` 和 `start-frontend.bat` 一键启动。

---

### 重要说明

| 注意事项 | 本地开发 | Docker 部署 |
|----------|:---------:|:-----------:|
| 数据库 | 本机 MySQL (3306) | 容器内 MySQL (3307→3306) |
| Redis | 可选（代码已兼容无 Redis） | 容器自带 |
| Nacos | 可选（关闭 fail-fast） | 容器自带 |
| Feign 调用 | `http://localhost:808x` | `http://容器名:808x` |
| Gateway 路由 | `http://localhost:808x` | `http://容器名:808x` |
| 中文乱码 | 无 | 已修复（UTF-8 三层保障） |

---

## ⚙️ 微服务配置要点

### Nacos 配置中心

所有服务的共享配置托管在 Nacos，启动时自动拉取：

| Data ID | 内容 |
|---------|------|
| `common-config.yaml` | 公共配置（JWT密钥、Redis地址等） |
| `gateway-routes.yaml` | 网关路由规则 |
| `sentinel-rules.yaml` | Sentinel 流控/熔断规则 |

### Sentinel 流控规则示例

| 资源 | 规则类型 | 阈值 |
|------|----------|------|
| `POST:/api/borrows` | QPS 限流 | 50/s |
| `GET:/api/books` | QPS 限流 | 200/s |
| `POST:/api/auth/login` | QPS 限流 | 10/s（防爆破） |

### Seata 分布式事务

借书操作（`POST /api/borrows`）涉及两个服务：
1. **book-service**：扣减图书库存
2. **borrow-service**：创建借阅记录

使用 Seata AT 模式，通过 `@GlobalTransactional` 注解保证两阶段提交，确保库存和借阅记录的一致性。

---

## 📦 环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| `NACOS_SERVER_ADDR` | Nacos 地址 | `localhost:8848` |
| `MYSQL_HOST` | MySQL 主机 | `localhost` |
| `MYSQL_PORT` | MySQL 端口 | `3306` |
| `REDIS_HOST` | Redis 主机 | `localhost` |
| `REDIS_PORT` | Redis 端口 | `6379` |
| `JWT_SECRET` | JWT 签名密钥 | (随机生成) |
| `SEATA_TX_GROUP` | Seata 事务组 | `library_tx_group` |

---

## 📄 许可证

MIT License

---

## 🙋 贡献

欢迎提交 Issue 和 Pull Request！
