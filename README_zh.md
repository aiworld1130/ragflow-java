# ragflow-java
java语言使用spring ai 重写ragflow项目

## 1. 项目概述与目标

- **RagFlow** 是一个基于 RAG（检索增强生成）的知识库问答系统，支持文档上传、解析、向量化存储、检索和 LLM 对话。
- **目标**：使用 Java 技术栈完整重写后端服务，保持与原项目功能一致，并利用 Java 生态的优势（稳定性、性能、类型安全）提供可扩展的企业级 RAG 引擎。
- **非目标**：前端部分保留原有 React 实现，但项目聚焦java后端。

## 2. 技术栈选择

| 模块       | 技术/框架                                                    |
| :--------- | :----------------------------------------------------------- |
| 基础框架   | Spring Boot 3.x + Spring WebFlux（或 MVC）                   |
| 数据库     | PostgreSQL + pgvector（向量扩展） / Elasticsearch（或 OpenSearch） |
| 对象存储   | MinIO / 阿里云OSS / AWS S3（用于存储原始文档）               |
| 文档解析   | Apache Tika / PDFBox / POI（解析 PDF、Word、PPT、Excel 等）  |
| 文本分块   | LangChain4j 内置的分块器 / 自定义分块逻辑                    |
| 向量化     | ONNX Runtime + 预训练 embedding 模型（如 BAAI/bge-small-zh） |
|            | 或调用外部 API（OpenAI / 智谱 AI 等）                        |
| LLM 接入   | LangChain4j（支持 OpenAI、Azure、本地模型）                  |
| 搜索引擎   | Elasticsearch / PostgreSQL 全文搜索（混合检索）              |
| 任务调度   | Spring 调度 / Quartz（用于异步文档解析和索引）               |
| 消息队列   | RabbitMQ / Kafka（可选，用于解耦耗时任务）                   |
| 安全与认证 | Spring Security + JWT / OAuth2                               |
| API 文档   | SpringDoc OpenAPI (Swagger)                                  |
| 构建工具   | Maven（或 Gradle）                                           |

## 3. 系统架构设计

```
┌─────────────────────────────────────────────────────────┐
│                       客户端 (React/App)                 │
└────────────────────────────┬────────────────────────────┘
                             │ HTTP/WebSocket
┌────────────────────────────▼────────────────────────────┐
│                      API Gateway (Spring Cloud Gateway)  │
│                         (可选，如需要)                     │
└────────────────────────────┬────────────────────────────┘
                             │
┌────────────────────────────▼────────────────────────────┐
│                       RagFlow 后端服务                    │
│  ┌─────────────┐ ┌─────────────┐ ┌───────────────────┐  │
│  │ 文档管理模块 │ │ 知识库模块   │ │   对话管理模块    │  │
│  └─────────────┘ └─────────────┘ └───────────────────┘  │
│  ┌─────────────┐ ┌─────────────┐ ┌───────────────────┐  │
│  │ 解析与分块   │ │ 向量化与索引 │ │  检索与重排序    │  │
│  └─────────────┘ └─────────────┘ └───────────────────┘  │
└─────────────────────────────────────────────────────────┘
       │               │               │               │
       ▼               ▼               ▼               ▼
┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐
│   PostgreSQL ││ Elasticsearch││   MinIO     ││  LLM 服务     │
│  (业务数据)    ││  (向量/全文)  ││ (文档存储)    ││ (OpenAI等)   │
└─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘
```

## 4.项目目录结构（Maven）

```bash
ragflow-java/
├── pom.xml                             # 父 POM
├── ragflow-common/                     # 公共模块
│   ├── pom.xml
│   └── src/main/java/com/ragflow/common
│       ├── exception/                   # 全局异常
│       ├── utils/                       # 工具类
│       └── constant/                    # 常量
├── ragflow-core/                        # 核心业务模块
│   ├── pom.xml
│   └── src/main/java/com/ragflow/core
│       ├── document/                    # 文档管理
│       │   ├── controller/
│       │   ├── service/
│       │   ├── repository/
│       │   └── entity/
│       ├── parser/                      # 解析与分块
│       │   ├── ParserFactory.java
│       │   ├── TextSplitter.java
│       │   └── entity/Chunk.java
│       ├── embedding/                   # 向量化
│       │   ├── EmbeddingService.java
│       │   └── model/EmbeddingModel.java
│       ├── vectorstore/                 # 向量数据库
│       │   ├── VectorStore.java
│       │   └── impl/ElasticsearchVectorStore.java
│       ├── knowledge/                   # 知识库
│       │   ├── controller/
│       │   ├── service/
│       │   └── entity/
│       ├── retrieval/                   # 检索与重排序
│       │   ├── Retriever.java
│       │   └── Reranker.java
│       ├── chat/                        # 对话管理
│       │   ├── controller/
│       │   ├── service/
│       │   ├── entity/
│       │   └── stream/                  # SSE 流式处理
│       ├── user/                        # 用户认证
│       │   ├── controller/
│       │   ├── service/
│       │   ├── repository/
│       │   └── entity/
│       └── task/                        # 异步任务
│           ├── DocumentIndexTask.java
│           └── config/AsyncConfig.java
├── ragflow-api/                         # API 入口模块
│   ├── pom.xml
│   └── src/main/java/com/ragflow/api
│       ├── RagflowApplication.java      # Spring Boot 启动类
│       ├── config/                      # 全局配置（Swagger, Security, CORS）
│       └── controller/                  # 组合 Controller（或直接使用 core 中的）
├── ragflow-infrastructure/              # 基础设施（数据库、消息队列配置）
│   ├── pom.xml
│   └── src/main/java/com/ragflow/infra
│       ├── config/
│       ├── repository/                  # JPA Repository 实现
│       └── client/                      # 外部客户端（LLM, MinIO）
└── docker/                              # Docker 编排文件
    ├── Dockerfile
    └── docker-compose.yml
```

