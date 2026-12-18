# 基于 RAG 的高校教务智能咨询系统

> 北京语言大学信息科学学院 2026 届本科毕业设计
>
> 作者：潘瑾钰　指导教师：项若曦

面向高校教务管理场景的智能咨询与人机协同服务系统。系统将教务规章、培养方案、课程资料等非结构化文档构建为专属知识库，学生提问时先检索知识库、再由大语言模型基于检索结果生成带原文引用的回答；AI 无法解决的问题则转入工单，由管理员分配给教师，通过实时聊天完成人工兜底，形成「AI 先答、老师守后」的服务闭环。

## 背景与目标

传统高校教务系统普遍存在信息分散、咨询响应滞后、智能化程度低的问题：学生找不到政策依据，教师反复回答同质化问题，管理员协同压力大。通用大模型直接答疑又容易产生与校内规则不符的「幻觉」。

本系统针对这三个痛点设计：

- **答得准**：回答基于校内教务知识库检索生成，并附带所引用的原文片段，可追溯；
- **兜得住**：AI 解决不了的问题一键转工单，管理员分配、教师实时答疑，处理结果沉淀回系统；
- **管得动**：教师上传资料、管理员审核解析并全量重构向量知识库，知识更新不依赖重新训练模型。

## 核心功能

### 学生端

- 仪表盘：课表查询（按学期切换）、学分进度、培养方案查看；
- 教务知识库：检索、在线浏览与下载经审核的教学资料；
- 智能咨询：向教务智能体提问，获得带知识库原文引用的回答，问答记录持久化；
- 工单中心：提交反馈/投诉、撤回未处理工单、查看处理结果，与教师实时聊天。

### 教师端

- 授课安排与选课学生名单查看，成绩录入与修读状态变更（状态变更自动联动学分统计）；
- 上传教学资料，供管理员审核后进入知识库；
- 处理管理员分配的工单，与学生一对一实时沟通，未读消息红点提醒。

### 管理员端

- 用户、课程、排课、培养方案、公告等基础教务数据管理；
- 工单枢纽：将学生问题分配给对应教师，监测 AI 聊天记录作为优化依据；
- 知识库运维：文件下载审核、Apache Tika 文本解析、推送至 Python 端、控制向量知识库全量重构。

## 系统架构

```mermaid
flowchart LR
    subgraph 前端
        V[Vue 2 + Element UI<br/>学生 / 教师 / 管理员三端]
    end
    subgraph 业务后端
        S[Spring Boot<br/>REST API · JWT 鉴权 · WebSocket]
        M[(MySQL<br/>业务数据)]
    end
    subgraph 算法端
        P[FastAPI<br/>RAG 接口]
        L[LangChain<br/>检索问答链]
        C[(Chroma<br/>向量知识库)]
        E[BAAI/bge-large-zh-v1.5<br/>文本向量化]
        D[DeepSeek API<br/>答案生成]
    end
    V -->|HTTP / WebSocket| S
    S --> M
    S -->|HTTP 调用| P
    P --> L
    L --> C
    L --> E
    L --> D
```

三部分职责划分：

| 模块 | 目录 | 职责 |
| --- | --- | --- |
| 前端 | `vue/` | 三角色界面、路由、状态展示，Axios 调用后端，WebSocket 实时聊天 |
| 业务后端 | `springboot/` | 教务业务逻辑、JWT 角色鉴权、工单流转、文件上传与 Tika 解析、调用 Python RAG 接口 |
| 算法端 | `python/` | 知识库构建与重构、向量检索、LangChain 问答链编排 |

## RAG 工作流

**离线建库**：教师上传 Word/PDF 等教学文档 → 管理员审核 → Apache Tika 提取纯文本 → 推送至 Python 端存入 `python/my_knowledge/` → 管理员在合适时机触发全量重构：文本按 500 字切分、100 字重叠，经 bge-large-zh-v1.5 向量化后写入 Chroma。

**在线问答**：学生提问 → 问题入库 → Java 端调用 Python `/ask` 接口（60 秒超时容错）→ 问题向量化后在 Chroma 中召回最相关的 5 个片段 → 片段与问题拼接为提示词 → DeepSeek 基于上下文生成回答并标注引用原文 → 回答入库并返回前端。Python 服务异常时前端提示服务暂不可用，并引导学生转工单。

Python 端接口：

| 接口 | 说明 |
| --- | --- |
| `POST /ask` | 智能咨询问答 |
| `POST /admin/push` | 增量推送一篇知识文档并写入向量库 |
| `POST /admin/train` | 清空旧库，扫描 `my_knowledge/` 全量重构向量知识库 |

## 技术栈

| 层 | 技术 |
| --- | --- |
| 前端 | Vue 2.6、Element UI、Vue Router、Axios、ECharts、wangEditor |
| 业务后端 | Spring Boot 2.5.9（JDK 1.8）、MyBatis、PageHelper、Hutool、java-jwt、WebSocket、Apache Tika |
| 算法端 | Python、FastAPI、LangChain、Chroma、HuggingFace Embeddings |
| 模型 | BAAI/bge-large-zh-v1.5（向量化）、DeepSeek（答案生成）、Moonshot API（文件与对话工具类） |
| 数据库 | MySQL（业务数据）、Chroma（向量数据） |

## 项目结构

```text
graduate/
├── vue/            # 前端（学生 / 教师 / 管理员三端）
├── springboot/     # 业务后端
├── python/
│   ├── api.py                  # FastAPI RAG 接口
│   ├── embedding_download.py   # 下载 bge 向量化模型
│   └── my_knowledge/           # 知识库源文档（示例）
├── rag.sql         # 数据库脚本（待补充，见下方说明）
└── .gitignore
```

## 快速开始

### 环境要求

- JDK 1.8、Maven
- Node.js 与 npm
- Python 3.9+
- MySQL 5.7+

### 1. 数据库

创建名为 `rag` 的数据库。注意：仓库中的 `rag.sql` 目前为空文件，建表脚本尚未随仓库提供，表结构可参考论文第四章的数据库设计（`admin`、`user`、`course`、`schedule`、`plan`、`plan_course`、`all_file`、`ai_chat`、`chat_group`、`chat_info`、`complain`、`notice` 等表）。

### 2. Python 算法端（端口 5000）

```bash
cd python
pip install fastapi uvicorn pydantic langchain-core langchain-huggingface \
  langchain-openai langchain-chroma langchain-community \
  langchain-text-splitters chromadb huggingface-hub modelscope python-dotenv
```

向量化模型不随仓库分发，先运行 `embedding_download.py` 下载 BAAI/bge-large-zh-v1.5，并把 `api.py` 与 `embedding_download.py` 中的模型路径改成你本机的实际路径。然后设置环境变量并启动：

```bash
# DeepSeek API Key（代码通过 OpenAI 兼容接口调用）
export OPENAI_API_KEY=你的DeepSeekKey
python api.py
```

### 3. Spring Boot 后端（端口 8673）

数据库密码等敏感配置通过环境变量注入，不要写回代码：

```bash
export DB_PASSWORD=你的MySQL密码
export MOONSHOT_API_KEY=你的MoonshotKey
export USER_DEFAULT_PASSWORD=新建用户的默认密码
cd springboot
mvn spring-boot:run
```

数据库连接配置在 `springboot/src/main/resources/application.yml`，默认连接本机 MySQL 的 `rag` 库。

### 4. 前端（端口 8080）

在 `vue/` 下新建 `.env.development`（该文件已被 `.gitignore` 排除，不随仓库分发）：

```text
VUE_APP_BASEURL=http://localhost:8673
```

然后启动：

```bash
cd vue
npm install
npm run serve
```

浏览器打开 http://localhost:8080 ，按学生 / 教师 / 管理员角色登录。

## 测试

系统采用黑盒测试，覆盖三类角色的登录注册、课表与培养方案查询、知识库检索下载、智能咨询（含 Python 服务异常时的容错提示）、工单提交与分配、成绩管理、文件解析与知识库重构等场景，测试用例均通过，核心业务流程运行稳定。

## 后续展望

- 优化 RAG 检索精度，增加多轮对话与记忆能力；
- 扩展选课、学情分析等教务功能，适配移动端；
- 引入缓存与安全加固，提升并发性能与数据安全性；
- 补充完整的数据库建表脚本与部署文档。

## 说明

本仓库为本科毕业设计成果，代码中不包含任何 API Key 与数据库密码，运行所需的密钥均通过环境变量注入。仓库未添加开源许可证，如需转载或使用请先联系作者。
