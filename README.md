# Agent Search - AI 智能助手

基于 **Spring AI Alibaba + Qwen3.7-Max** 构建的 AI Agent 应用，具备工具调用、上下文记忆、任务规划能力，并提供 Glassmorphism 风格的现代化 Web 聊天界面。

## 核心功能

- **工具调用**: 5 种内置工具（网页搜索、天气查询、数学计算、日期时间、文件管理），Agent 根据意图自动选择
- **上下文记忆**: 基于 MessageChatMemoryAdvisor 实现多轮对话记忆，按会话 ID 隔离
- **任务规划**: 复杂任务自动分解为子任务并逐步执行
- **Web 界面**: Glassmorphism 深色主题，SSE 流式输出，Markdown 渲染

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Spring Boot 3.4.x + Spring AI 1.0.0 + Spring AI Alibaba 1.0.0.2 |
| 模型 | Qwen3.7-Max (via DashScope API) |
| 数据库 | H2 |
| 前端 | Vue 3 + Vite + TailwindCSS |

## 快速开始

### 前置条件

- JDK 17+
- Maven 3.6.3+
- Node.js 18+
- DashScope API Key

### 1. 配置 API Key

设置环境变量：

```bash
# Linux/macOS
export AI_DASHSCOPE_API_KEY=sk-your-api-key

# Windows
set AI_DASHSCOPE_API_KEY=sk-your-api-key
```

或在 `application.yml` 中直接配置（不推荐）：

```yaml
spring:
  ai:
    dashscope:
      api-key: sk-your-api-key
```

### 2. 启动后端

```bash
cd agent-search
mvn spring-boot:run
```

后端运行在 http://localhost:8080

### 3. 启动前端

```bash
cd agent-search/frontend
npm install
npm run dev
```

前端运行在 http://localhost:5173

### 4. 访问应用

打开浏览器访问 http://localhost:5173

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/chat` | 同步聊天 |
| POST | `/api/chat/stream` | 流式聊天 (SSE) |
| GET | `/api/conversations` | 获取会话列表 |
| GET | `/api/conversations/{id}/messages` | 获取会话消息 |
| DELETE | `/api/conversations/{id}` | 删除会话 |

## 项目结构

```
agent-search/
├── pom.xml
├── src/main/java/com/example/agent/
│   ├── AgentApplication.java
│   ├── config/          # AI 和 Web 配置
│   ├── controller/      # REST API
│   ├── agent/           # Agent 服务层
│   ├── tools/           # @Tool 工具类
│   └── model/           # DTO 模型
├── src/main/resources/
│   ├── application.yml
│   └── schema.sql
└── frontend/            # Vue3 前端
    ├── src/components/  # Vue 组件
    └── ...
```
