# 📚 图书管理系统 (Library Management System)

一个功能完善的图书管理系统，支持图书的借阅、归还、查询与管理，采用前后端分离架构，支持 Docker 一键部署。

---

## 🏗️ 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| **前端** | Vue 3 + Element Plus + Axios | SPA 单页应用，响应式布局 |
| **后端** | Spring Boot 2.7 + MyBatis-Plus | RESTful API，统一响应格式 |
| **数据库** | MySQL 8.0 | 持久化存储 |
| **缓存** | Redis 7 | 会话管理 & 热点数据缓存 |
| **认证** | Spring Security + JWT | 无状态鉴权 |
| **部署** | Docker + Docker Compose | 一键部署 |

---

## 🎯 功能模块

### 1. 用户管理
- 用户注册 / 登录 / 退出
- 个人信息查看与修改
- 角色权限控制（**管理员** / **普通读者**）

### 2. 图书管理（管理员）
- 图书录入（ISBN、书名、作者、出版社、分类、库存等）
- 图书信息编辑与删除
- 图书库存管理（入库 / 出库）
- 图书分类管理

### 3. 图书检索
- 按书名模糊搜索
- 按作者 / ISBN 精确搜索
- 按分类筛选
- 分页展示

### 4. 借阅管理
- 借书（校验库存 & 读者借阅上限）
- 还书（自动计算是否逾期）
- 续借（延长借阅期限）
- 借阅记录查询（个人 / 全局）

### 5. 公告系统
- 管理员发布公告
- 首页公告展示

### 6. 数据统计（管理员）
- 图书借阅排行榜
- 读者活跃度统计
- 逾期统计

---

## 📁 项目结构

```
Library-Management-System/
├── client/                          # 前端项目 (Vue 3)
│   ├── public/
│   ├── src/
│   │   ├── api/                     # API 请求封装
│   │   ├── assets/                  # 静态资源
│   │   ├── components/              # 公共组件
│   │   ├── router/                  # 路由配置
│   │   ├── store/                   # Pinia 状态管理
│   │   ├── views/                   # 页面视图
│   │   │   ├── Login.vue            # 登录页
│   │   │   ├── Register.vue         # 注册页
│   │   │   ├── Home.vue             # 首页
│   │   │   ├── BookList.vue         # 图书列表
│   │   │   ├── BookDetail.vue       # 图书详情
│   │   │   ├── BorrowManage.vue     # 借阅管理
│   │   │   ├── UserCenter.vue       # 个人中心
│   │   │   └── admin/               # 管理后台
│   │   │       ├── Dashboard.vue    # 数据看板
│   │   │       ├── BookManage.vue   # 图书管理
│   │   │       ├── UserManage.vue   # 用户管理
│   │   │       └── NoticeManage.vue # 公告管理
│   │   ├── utils/                   # 工具函数
│   │   ├── App.vue
│   │   └── main.js
│   ├── package.json
│   ├── vite.config.js
│   └── Dockerfile
│
├── server/                          # 后端项目 (Spring Boot)
│   ├── src/main/java/com/library/
│   │   ├── LibraryApplication.java  # 启动类
│   │   ├── config/                  # 配置类 (Security, CORS, MyBatis-Plus)
│   │   ├── controller/              # 控制器层
│   │   │   ├── AuthController.java
│   │   │   ├── BookController.java
│   │   │   ├── BorrowController.java
│   │   │   ├── UserController.java
│   │   │   └── NoticeController.java
│   │   ├── service/                 # 业务逻辑层
│   │   │   ├── impl/
│   │   │   ├── AuthService.java
│   │   │   ├── BookService.java
│   │   │   ├── BorrowService.java
│   │   │   ├── UserService.java
│   │   │   └── NoticeService.java
│   │   ├── mapper/                  # 数据访问层 (MyBatis-Plus)
│   │   ├── entity/                  # 实体类
│   │   │   ├── User.java
│   │   │   ├── Book.java
│   │   │   ├── Borrow.java
│   │   │   └── Notice.java
│   │   ├── dto/                     # 数据传输对象
│   │   ├── common/                  # 公共类
│   │   │   ├── Result.java          # 统一响应
│   │   │   ├── PageResult.java      # 分页响应
│   │   │   └── GlobalExceptionHandler.java
│   │   └── utils/                   # 工具类 (JWT 工具等)
│   ├── src/main/resources/
│   │   ├── application.yml          # 主配置
│   │   ├── application-dev.yml      # 开发环境配置
│   │   └── application-prod.yml     # 生产环境配置
│   ├── sql/                         # 数据库初始化脚本
│   │   └── init.sql
│   ├── pom.xml
│   └── Dockerfile
│
├── docker-compose.yml               # 一键部署编排
└── README.md
```

---

## 🗄️ 数据库设计

### 核心表

| 表名 | 说明 | 主要字段 |
|------|------|----------|
| `user` | 用户表 | id, username, password, nickname, email, role, status |
| `book` | 图书表 | id, isbn, title, author, publisher, category, stock, cover |
| `borrow` | 借阅记录表 | id, user_id, book_id, borrow_time, due_time, return_time, status |
| `notice` | 公告表 | id, title, content, publisher_id, create_time |
| `category` | 分类表 | id, name, description |

### ER 关系图

```mermaid
erDiagram
    USER ||--o{ BORROW : "借阅"
    BOOK ||--o{ BORROW : "被借阅"
    USER ||--o{ NOTICE : "发布"
    BOOK }o--|| CATEGORY : "属于"
    
    USER {
        bigint id PK "用户ID"
        varchar username "用户名"
        varchar password "密码(加密)"
        varchar role "角色(admin/reader)"
        tinyint status "状态"
    }
    
    BOOK {
        bigint id PK "图书ID"
        varchar isbn "ISBN"
        varchar title "书名"
        varchar author "作者"
        int stock "库存数量"
    }
    
    BORROW {
        bigint id PK "记录ID"
        bigint user_id FK "用户ID"
        bigint book_id FK "图书ID"
        datetime borrow_time "借阅时间"
        datetime due_time "应还时间"
        datetime return_time "实际归还时间"
        tinyint status "状态"
    }
    
    CATEGORY {
        int id PK "分类ID"
        varchar name "分类名称"
    }
    
    NOTICE {
        bigint id PK "公告ID"
        varchar title "标题"
        text content "内容"
        bigint publisher_id FK "发布者ID"
    }
```

---

## 🚀 快速开始

### 方式一：Docker Compose 部署（推荐）

```bash
# 1. 克隆项目
git clone https://github.com/beihangly/Library-Management-System.git
cd Library-Management-System

# 2. 一键启动（包含前端、后端、MySQL、Redis）
docker-compose up -d

# 3. 访问系统
# 前端：http://localhost
# 后端 API：http://localhost:8080
# 默认管理员账号：admin / admin123
```

### 方式二：本地开发环境

#### 环境要求

- **JDK** 1.8+
- **Node.js** 16+
- **MySQL** 8.0+
- **Redis** 7.0+
- **Maven** 3.6+

#### 后端启动

```bash
# 1. 进入后端目录
cd server

# 2. 初始化数据库（在 MySQL 中执行 sql/init.sql）

# 3. 修改 application-dev.yml 中的数据库连接信息

# 4. 编译运行
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

#### 前端启动

```bash
# 1. 进入前端目录
cd client

# 2. 安装依赖
npm install

# 3. 启动开发服务器
npm run dev

# 4. 访问 http://localhost:5173
```

---

## 🔌 API 接口概览

| 模块 | 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|------|
| 认证 | POST | `/api/auth/login` | 用户登录 | 公开 |
| 认证 | POST | `/api/auth/register` | 用户注册 | 公开 |
| 图书 | GET | `/api/books` | 图书列表（分页+搜索） | 登录 |
| 图书 | GET | `/api/books/{id}` | 图书详情 | 登录 |
| 图书 | POST | `/api/books` | 新增图书 | 管理员 |
| 图书 | PUT | `/api/books/{id}` | 编辑图书 | 管理员 |
| 图书 | DELETE | `/api/books/{id}` | 删除图书 | 管理员 |
| 借阅 | POST | `/api/borrows` | 借书 | 登录 |
| 借阅 | PUT | `/api/borrows/{id}/return` | 还书 | 登录 |
| 借阅 | PUT | `/api/borrows/{id}/renew` | 续借 | 登录 |
| 借阅 | GET | `/api/borrows` | 借阅记录 | 登录 |
| 用户 | GET | `/api/users/me` | 个人信息 | 登录 |
| 用户 | PUT | `/api/users/me` | 修改信息 | 登录 |
| 用户 | GET | `/api/users` | 用户列表 | 管理员 |
| 公告 | GET | `/api/notices` | 公告列表 | 公开 |
| 公告 | POST | `/api/notices` | 发布公告 | 管理员 |

---

## 📦 环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| `MYSQL_HOST` | MySQL 主机 | `localhost` |
| `MYSQL_PORT` | MySQL 端口 | `3306` |
| `MYSQL_DATABASE` | 数据库名 | `library_db` |
| `MYSQL_USER` | 数据库用户 | `root` |
| `MYSQL_PASSWORD` | 数据库密码 | `root123` |
| `REDIS_HOST` | Redis 主机 | `localhost` |
| `REDIS_PORT` | Redis 端口 | `6379` |
| `JWT_SECRET` | JWT 签名密钥 | (随机生成) |

---

## 📄 许可证

MIT License

---

## 🙋 贡献

欢迎提交 Issue 和 Pull Request！
