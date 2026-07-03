# 大学生自律打卡系统

一个基于Vue3 + SpringBoot + FastAPI的大学生自律打卡系统，集成AI智能分析功能。

## 项目结构

```
self-discipline/
├── frontend/              # Vue3前端项目
│   ├── src/
│   │   ├── api/          # API接口
│   │   ├── router/       # 路由配置
│   │   ├── stores/       # Pinia状态管理
│   │   ├── views/        # 页面组件
│   │   └── App.vue       # 根组件
│   └── package.json
├── java-backend/          # SpringBoot后端
│   ├── src/main/java/
│   │   ├── com.selfdiscipline/
│   │   │   ├── config/   # 配置类
│   │   │   ├── controller/ # 控制器
│   │   │   ├── entity/   # 实体类
│   │   │   ├── mapper/   # MyBatis Mapper
│   │   │   ├── service/  # 服务层
│   │   │   └── util/     # 工具类
│   │   └── resources/
│   │       └── application.yml
│   └── pom.xml
├── python-ai-service/     # Python AI微服务
│   ├── services/          # AI服务
│   ├── tasks/             # Celery异步任务
│   ├── main.py           # FastAPI主应用
│   ├── celery_config.py  # Celery配置
│   └── requirements.txt
├── docs/                  # 文档
│   └── init.sql          # 数据库初始化脚本
├── 设计方案.md
└── 核心架构说明.md
```

## 技术栈

### 前端
- Vue 3.4 + Vite 5
- TypeScript
- Pinia状态管理
- Element Plus UI组件库
- Axios网络请求
- Mermaid.js图表渲染

### Java后端
- Spring Boot 2.7
- Spring Security + JWT认证
- MyBatis-Plus ORM
- MySQL 8.0
- Redis缓存
- MinIO对象存储

### Python AI微服务
- FastAPI Web框架
- LangChain + LangGraph AI编排
- DashScope (阿里百炼) 大模型
- ChromaDB向量数据库
- Celery异步任务队列
- OpenCV图片处理

## 快速开始

### 1. 环境准备

- Node.js 18+
- JDK 11+
- Python 3.10+
- MySQL 8.0
- Redis 6+

### 2. 数据库初始化

```bash
mysql -u root -p < docs/init.sql
```

### 3. 启动Java后端

```bash
cd java-backend
mvn spring-boot:run
```

### 4. 启动Python AI服务

```bash
cd python-ai-service
pip install -r requirements.txt
# 配置.env文件中的DASHSCOPE_API_KEY
python main.py
```

### 5. 启动Celery Worker

```bash
cd python-ai-service
celery -A celery_config worker --loglevel=info
```

### 6. 启动前端

```bash
cd frontend
npm install
npm run dev
```

## 功能特性

### 学生端
- 自定义打卡任务管理
- 多种打卡方式（文字/图片/定位/视频）
- AI智能计划生成
- 数据统计与分析
- 积分勋章体系
- AI虚拟搭子

### 管理员端
- 学生信息管理
- 打卡记录审核
- AI异常行为检测
- 班级数据统计
- 公告通知管理

### AI功能
- 智能对话问答
- 自律计划生成
- 打卡图片核验
- 行为预测分析
- 个性化报告生成

## 配置说明

### 环境变量

Python AI服务需要配置以下环境变量：

```env
DASHSCOPE_API_KEY=your_api_key
CHROMA_PERSIST_DIR=./chroma_db
INTERNAL_TOKEN=internal-ai-service-token-2024
REDIS_URL=redis://localhost:6379/0
```

## 开发说明

### API文档

启动Python AI服务后，访问 http://localhost:8000/docs 查看API文档。

### 代码规范

- 前端使用TypeScript严格模式
- Java后端遵循阿里巴巴Java开发手册
- Python代码遵循PEP 8规范

## 许可证

MIT License