# 🏨 酒店房间管理系统

> **智慧酒店运营中枢** — 一站式覆盖房型配置、实时调价、入住登记、续房消费与结账退房全流程，让酒店前台管理高效、透明、可追溯。

---

## 🛠 技术栈

- **Frontend**: Vue 3 + Element Plus + Vite + Pinia
- **Backend**: Java Spring Boot 2.7 + MyBatis-Plus
- **Database**: H2 默认内存库，兼容 MySQL 模式
- **Infra**: Dockerfile 单镜像启动

---

## 🏗️ 系统架构

```mermaid
flowchart LR
    User[用户浏览器] -->|HTTP :8080| Backend[Spring Boot :8080]
    Backend -->|静态资源| Frontend[Vue 构建产物]
    Backend -->|JDBC| DB[(H2)]
```

### 核心模块职责

| 模块 | 职责 |
|------|------|
| 房间类型管理 | 房型CRUD、照片、报价、容量配置 |
| 房间管理 | 房间号分配、状态流转(空闲/入住/维护) |
| 房价管理 | 实时调价 + 历史记录，入住锁价不受影响 |
| 入住管理 | 身份证录入、房间选择、押金自动计算 |
| 续房管理 | 续住天数、押金差额计算与补缴 |
| 消费管理 | 餐饮/饮料/其他消费，从押金余额扣除 |
| 结账管理 | 费用明细预览、退还押金自动结算 |
| 查询统计 | 按时间/房型/房间号多维查询与营收统计 |

---

## 💾 数据库设计

```mermaid
erDiagram
    sys_user {
        bigint id PK
        varchar username UK
        varchar password
        varchar nickname
        varchar role
        int status
    }
    room_type {
        bigint id PK
        varchar name UK
        decimal price
        int capacity
        int status
    }
    room {
        bigint id PK
        varchar room_number UK
        bigint room_type_id FK
        int floor
        varchar status
    }
    price_adjustment {
        bigint id PK
        bigint room_type_id FK
        decimal old_price
        decimal new_price
        varchar reason
    }
    check_in_record {
        bigint id PK
        varchar guest_name
        varchar id_card
        bigint room_id FK
        decimal check_in_price
        int planned_days
        decimal deposit
        decimal deposit_balance
        varchar status
    }
    renewal_record {
        bigint id PK
        bigint check_in_id FK
        int extra_days
        decimal extra_deposit
    }
    consumption_record {
        bigint id PK
        bigint check_in_id FK
        varchar category
        decimal amount
    }

    room_type ||--o{ room : "包含"
    room_type ||--o{ price_adjustment : "调价记录"
    room ||--o{ check_in_record : "入住记录"
    check_in_record ||--o{ renewal_record : "续房记录"
    check_in_record ||--o{ consumption_record : "消费记录"
```

---

## 🚀 快速启动 (Docker)

1. 确保 Docker 已运行。
2. 在交付目录执行：
   ```bash
   docker build -t hotel-management-3958 .
   ```
3. 启动容器：
   ```bash
   docker run --rm -p 8080:8080 hotel-management-3958
   ```
4. 访问系统：http://localhost:8080
5. 后端 API 基地址：http://localhost:8080/api

---

## 🔗 服务地址 (Services)

| 服务 | 地址 |
|------|------|
| Frontend | http://localhost:8080 |
| Backend API | http://localhost:8080/api |
| Database | 容器内 H2 |

---

## 🧪 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |

> 注册新用户默认为普通用户角色。

---

## 📷 功能介绍

### 1. 房间类型管理
管理酒店房型（标准间、单人间、豪华间、总统套房、家庭房），支持**图片上传**（拖拽/点击上传房型照片）、对外报价、容纳人数、启用/停用状态。

### 2. 房间管理
管理具体房间，每个房间归属一种房型。支持空闲/入住/维护三种状态，按房间号、类型、状态筛选查询。

### 3. 房价管理
对各房型实时调价，自动记录调价历史（含调整前后价格、原因、操作人）。**已入住客人不受调价影响，维持入住当天锁定价格。**

### 4. 入住管理
录入客人身份证号、姓名、联系电话，选择空闲房间，系统自动计算押金：
> 押金 = 房间单价 × 1.5 × 入住天数

### 5. 续房管理
在住客人到期续住，输入续住天数，系统自动判断押金余额是否充足：
- 余额充足：直接续房
- 余额不足：提示需补缴金额

### 6. 消费管理
客人凭房卡在酒店消费（餐饮、饮料、其他），消费从押金余额中扣除，余额不足时拒绝消费并提示。

### 7. 结账管理
选择在住客人，系统展示完整费用明细（房费 + 消费），自动计算应退还押金余额，确认后退房并释放房间。

### 8. 查询统计
支持按时间范围、房间类型、房间号多维度查询，展示入住次数、房费收入、消费收入统计数据。

---

## 📂 项目结构

```
repo/
├── README.md                    # 项目文档
├── db/
│   └── init.sql                 # 原 MySQL 初始化脚本
├── backend/
│   ├── settings.xml             # Maven 阿里云镜像加速
│   ├── pom.xml                  # Maven 依赖管理
│   └── src/main/
│       ├── java/com/hotel/
│       │   ├── HotelApplication.java
│       │   ├── common/          # 统一响应、异常处理
│       │   ├── config/          # 安全、MyBatis、数据初始化
│       │   ├── controller/      # REST API 控制器（含文件上传）
│       │   ├── dto/             # 数据传输对象
│       │   ├── entity/          # 数据库实体
│       │   ├── mapper/          # MyBatis Mapper
│       │   └── service/         # 业务逻辑层
│       └── resources/
│           ├── application.yml  # 应用配置
│           ├── schema.sql       # H2 建表脚本
│           └── data.sql         # H2 种子数据
└── frontend/
    ├── nginx.conf               # Nginx 反向代理配置
    ├── package.json             # 前端依赖
    ├── vite.config.js           # Vite 构建配置
    └── src/
        ├── main.js              # 应用入口
        ├── App.vue              # 根组件
        ├── api/                 # API 接口层
        ├── layout/              # 页面布局
        ├── router/              # 路由配置
        ├── store/               # Pinia 状态管理
        ├── styles/              # 全局样式
        ├── utils/               # 工具函数（请求拦截器）
        └── views/               # 页面组件
```

---

## 🔧 专业工程实践

### 1. 日志系统
- 后端使用 SLF4J + Logback，按模块分级输出（INFO/DEBUG/WARN/ERROR）
- 关键业务操作（入住、续房、消费、退房、调价）均记录结构化日志
- 通过 `docker logs <container>` 可查看完整运行日志

### 2. 错误处理
- 全局异常处理器 `GlobalExceptionHandler` 统一捕获并返回友好错误信息
- 前端请求拦截器实现消息去重（2秒内同一消息只显示一次）
- 业务异常标记 `_isBusinessError` 防止重复弹窗
- 统一响应格式 `{code, message, data}`

### 3. 数据校验
- 后端使用 `javax.validation` 注解校验（@NotBlank, @Pattern, @DecimalMin 等）
- 前端使用 Element Plus 表单校验规则
- 手机号/邮箱：空值可提交，填写则验证格式
- 身份证号：正则验证18位格式

### 4. 接口设计
- RESTful API 设计规范
- 统一 `/api` 前缀，模块化路由
- 分页查询统一参数 `pageNum/pageSize`
- 关联数据删除前检查，返回友好提示

### 5. 生产级特性清单

| 维度 | 状态 | 说明 |
|------|------|------|
| 容器化部署 | ✅ | Docker Compose 一键启动 |
| 数据持久化 | ✅ | MySQL Docker Volume + 上传文件 Volume |
| 数据初始化 | ✅ | 自动填充演示数据 |
| 中文不乱码 | ✅ | UTF-8MB4 全链路配置 |
| 文件上传 | ✅ | 图片上传 + 格式/大小校验 |
| 密码安全 | ✅ | BCrypt 加密 + 运行时修复 |
| 响应式布局 | ✅ | Element Plus 栅格系统 |
| 错误处理 | ✅ | 全局拦截 + 消息去重 |
| 输入校验 | ✅ | 前后端双重校验 |
| 权限控制 | ✅ | 管理员/普通用户角色区分 |
| ORM | ✅ | MyBatis-Plus，禁止拼接SQL |

---

## 🐳 Docker 镜像源配置

### 使用的镜像

| 技术栈 | 镜像 | 说明 |
|--------|------|------|
| MySQL | `mysql:8.0` | 数据库 |
| Java (构建) | `maven:3.9-eclipse-temurin-17` | Spring Boot 构建 |
| Java (运行) | `eclipse-temurin:17-jre` | 应用运行 |
| Node.js | `node:20-slim` | 前端构建 |
| Nginx | `nginx:alpine` | 前端生产环境 |

### 加速配置
- **npm**: 淘宝镜像 `https://registry.npmmirror.com`
- **Maven**: 阿里云镜像 `https://maven.aliyun.com/repository/public`

---

## 🔑 关键实现路径

1. **数据模型设计** → 7张核心表覆盖酒店业务全流程
2. **入住锁价机制** → 入住时记录当天房价，后续调价不影响在住客人
3. **押金流转引擎** → 入住计算 → 消费扣减 → 续房补缴 → 退房结算
4. **前后端联调** → Nginx 反向代理 + 统一 API 规范
5. **图片上传** → 房型照片上传替代 URL 输入，前后端双校验
6. **容器化交付** → Docker Compose 三服务编排，一键部署，上传文件持久化
