# 大学生自律打卡系统

一个基于 Vue3 + Spring Boot + FastAPI 的大学生自律打卡系统，集成 AI 智能助手功能。

## 项目结构

```
self-discipline/
├── frontend/                  # Vue3 前端项目（端口 3000）
│   ├── src/
│   │   ├── api/               # API 接口封装
│   │   ├── router/            # 路由配置
│   │   ├── stores/            # Pinia 状态管理
│   │   ├── styles/            # 全局样式与主题变量
│   │   ├── types/             # TypeScript 类型定义
│   │   ├── utils/             # 工具函数（Markdown 渲染等）
│   │   ├── views/             # 页面组件
│   │   │   ├── LoginView.vue      # 登录/注册
│   │   │   ├── HomeView.vue       # 首页（数据概览）
│   │   │   ├── TasksView.vue      # 打卡任务管理
│   │   │   ├── RecordsView.vue    # 打卡记录
│   │   │   ├── StatisticsView.vue # 数据统计
│   │   │   ├── AiView.vue         # AI 助手
│   │   │   └── ProfileView.vue    # 个人中心
│   │   ├── App.vue
│   │   └── main.ts
│   └── package.json
├── java-backend/              # Spring Boot 后端（端口 8080，context-path: /api）
│   ├── src/main/java/com/selfdiscipline/
│   │   ├── common/            # 通用类（Result、全局异常处理、业务异常）
│   │   ├── config/            # 配置类（Security、CORS、JWT、Redis、MinIO 等）
│   │   ├── controller/        # 控制器（Auth、User、Task、PunchRecord、AI、File 等）
│   │   ├── entity/            # 实体类（User、Task、PunchRecord、TaskType 等）
│   │   ├── mapper/            # MyBatis-Plus Mapper
│   │   ├── service/           # 服务层接口与实现
│   │   └── util/              # 工具类（JWT 工具）
│   ├── src/main/resources/
│   │   └── application.yml    # 应用配置
│   └── pom.xml
├── python-ai-service/         # Python AI 微服务（端口 8000）
│   ├── main.py                # FastAPI 主应用
│   ├── celery_config.py       # Celery 配置
│   ├── requirements.txt       # Python 依赖
│   └── .env                   # 环境变量（API Key 等，不提交到 Git）
├── docs/                      # 文档与数据库脚本
├── 启动.bat                   # Windows 一键启动脚本
├── 停止.bat                   # Windows 一键停止脚本
├── AGENTS.md                  # AI Agent 协作指南
├── 设计方案.md                # 详细功能设计方案
└── 核心架构说明.md            # 技术架构说明
```

## 技术栈

### 前端
- Vue 3.4 + Vite 5
- TypeScript
- Pinia 状态管理
- Vue Router 路由
- Element Plus UI 组件库（主题色：#00C9A7）
- Axios 网络请求
- ECharts 数据可视化
- xlsx-js-style Excel 导出（带样式）
- Markdown 渲染（AI 对话内容）

### Java 后端
- Spring Boot 2.7.18
- Spring Security + JWT 认证授权
- MyBatis-Plus ORM
- MySQL 8.0
- Redis 缓存（Token 黑名单等）
- MinIO 对象存储（头像、文件上传）
- WebClient 远程调用 Python AI 服务

### Python AI 微服务
- FastAPI Web 框架 + Uvicorn
- LangChain AI 编排
- 阿里百炼 DashScope 大模型（兼容 OpenAI 接口）
- ChromaDB 向量数据库
- Celery 异步任务队列
- SSE 流式响应

## 快速开始

### 环境要求

- Node.js 18+
- JDK 17
- Python 3.12
- MySQL 8.0
- Redis 6+（可选，不启动时自动降级）

### 方式一：一键启动（推荐 Windows）

双击 `启动.bat`，脚本会自动完成：
1. 创建 Python 虚拟环境并安装依赖
2. 生成 `.env` 配置文件
3. 安装前端依赖
4. 配置 Maven 阿里云镜像
5. 检查 MySQL / Redis 运行状态
6. 启动 AI 服务、Java 后端、前端

停止服务双击 `停止.bat`。

### 方式二：手动启动

**1. 数据库初始化**

```bash
mysql -u root -p < docs/init.sql
```

**2. 启动 Java 后端**

```bash
cd java-backend
mvn spring-boot:run
```

**3. 启动 Python AI 服务**

```bash
cd python-ai-service
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
# 复制 .env 并配置 API Key
python main.py
```

**4. 启动前端**

```bash
cd frontend
npm install
npm run dev
```

### 访问地址

- 前端页面：http://localhost:3000
- 后端接口：http://localhost:8080/api
- AI 服务文档：http://localhost:8000/docs

## 已实现功能

### 用户模块
- 学号 + 密码登录/注册（未注册自动注册）
- JWT Token 认证，Redis Token 黑名单（登出失效）
- 个人信息管理（学号、姓名、班级、专业、手机号）
- 头像上传与预览（MinIO 存储）
- 密码修改

### 打卡任务模块
- 自定义打卡任务创建/删除（学习、运动、生活、自律四种类型）
- 任务权重设置（影响积分）
- 任务备注功能（持久化存储）
- 今日任务列表展示

### 打卡模块
- 一键签到打卡
- 连续打卡加成机制（连续天数越多，积分加成越高）
- 打卡积分计算（任务权重 × 连续系数）
- 防重复打卡（同一任务每天只能打一次）

### 打卡记录模块
- 按日期范围筛选（开始日期 / 结束日期独立选择）
- 按任务类型筛选（全部 / 学习 / 运动 / 生活 / 自律）
- 快捷范围切换（近一周 / 近一月）
- 实时统计（打卡天数、打卡次数、总积分、完成率）
- 类型标签可视化（四种类型不同颜色 + 图标）
- 打卡记录导出 Excel（带边框、居中、列宽自适应）

### 数据统计模块
- 核心数据概览（总积分、打卡天数、完成率、连续天数）
- 打卡趋势折线图（按日期展示完成数 / 待完成数）
- 类型分布饼图
- 打卡热力图（日历视图）
- 时间范围切换（本周 / 本月 / 本年）
- 统计报告导出 Excel（带合并单元格、分区标题）

### AI 助手模块
- 流式对话（SSE 打字机效果）
- 会话管理（新建、重命名、删除、搜索）
- 消息复制、重新生成
- Markdown 内容渲染
- 会话本地持久化
- 对话不中断（切换页面后回来继续生成）

### 首页
- 个人数据概览（积分、连续打卡、总打卡次数）
- 今日待办任务列表
- 最近打卡记录动态

## 安全特性

- Spring Security + JWT 无状态认证
- 所有业务接口需登录后访问（仅登录/注册放行）
- 任务级权限校验（用户只能操作自己的任务）
- BCrypt 密码加密存储
- CORS 可配置（开发环境允许所有来源，生产环境可限制域名）
- 全局异常处理（业务异常与系统异常分离，不泄露敏感信息）

## 配置说明

### Java 后端（application.yml）

```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/self_discipline
    username: root
    password: 1234
  redis:
    host: localhost
    port: 6379

jwt:
  secret: your-jwt-secret-key
  expiration: 86400000  # 24小时

minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minioadmin
  bucket-name: self-discipline

cors:
  allowed-origins: "*"  # 生产环境建议配置具体域名
```

### Python AI 服务（.env）

```env
# AI 大模型配置
AI_API_KEY=your-api-key
AI_API_BASE=https://api.example.com/v1
AI_MODEL_NAME=your-model-name

# 向量模型配置
DASHSCOPE_API_KEY=your-dashscope-key
DASHSCOPE_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode/v1

# 内部鉴权 Token（与 Java 后端配置一致）
INTERNAL_TOKEN=internal-ai-service-token-2024

# 向量数据库
CHROMA_PERSIST_DIR=./chroma_db

# Redis
REDIS_URL=redis://localhost:6379/0
```

## 开发说明

### 前端类型检查

```bash
cd frontend
npx vue-tsc --noEmit
```

### 后端编译

```bash
cd java-backend
mvn compile
```

### API 文档

启动 Python AI 服务后，访问 http://localhost:8000/docs 查看 Swagger API 文档。

### 代码规范

- 前端使用 TypeScript 严格模式
- Java 后端遵循阿里巴巴 Java 开发手册
- Python 代码遵循 PEP 8 规范

## 项目文档

- [核心架构说明.md](核心架构说明.md) — 技术架构、分层职责、技术栈详解
- [设计方案.md](设计方案.md) — 详细功能设计方案（含已实现与规划中功能）

## 许可证

MIT License
