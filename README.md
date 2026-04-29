# Spring AI Multi-Agent 客服示例项目

基于 **Spring Boot 4.0.3 + Spring AI 2.0.0-M3 + Java 21** 的多智能体（Multi-Agent）客服系统示例。

实现了文章中的核心模式：
- Orchestrator-Workers 并行编排
- 多专业 Agent（技术支持 / 产品 / 销售）
- Summary Agent 汇总输出
- Tool Calling（订单查询、工单创建、FAQ 检索）

---

## 1. 项目特性

- **任务拆解**：调度 Agent 自动将用户问题拆成多个子任务
- **并行执行**：多个 Worker Agent 通过虚拟线程并行处理
- **结果汇总**：Summary Agent 将多路结果整合为统一用户回复
- **工具调用**：通过 `@Tool` 暴露业务能力给 Agent 使用
- **REST API**：提供统一聊天入口

---

## 2. 环境要求

- JDK 21+
- Maven 3.9+
- 可用的 OpenAI 兼容接口 Key

---

## 3. 快速启动

### 3.1 配置环境变量

#### PowerShell
```powershell
$env:OPENAI_API_KEY="sk-xxxx"
# 可选：自定义中转地址
$env:OPENAI_BASE_URL="https://api.openai.com"
# 可选：自定义模型名
$env:OPENAI_CHAT_MODEL="gpt-4o-mini"
```

#### Bash
```bash
export OPENAI_API_KEY="sk-xxxx"
export OPENAI_BASE_URL="https://api.openai.com"
export OPENAI_CHAT_MODEL="gpt-4o-mini"
```

### 3.2 编译
```bash
./mvnw -DskipTests compile
```
Windows:
```powershell
.\mvnw.cmd -DskipTests compile
```

### 3.3 运行
```bash
./mvnw spring-boot:run
```
Windows:
```powershell
.\mvnw.cmd spring-boot:run
```

启动后默认端口：`8080`

---

## 4. 接口说明

### POST `/api/customer-service/chat`

请求体：
```json
{
  "message": "我买的手机充不进电，而且你们的App总是闪退，你们这是什么质量？"
}
```

响应体示例：
```json
{
  "reply": "非常抱歉给您带来不好的体验...",
  "actions": [
    "先使用原装充电器测试",
    "升级App到最新版本并清理缓存"
  ],
  "humanHandoff": true
}
```

字段说明：
- `reply`：给用户的最终整合回复
- `actions`：建议用户执行的动作列表
- `humanHandoff`：是否建议转人工

---

## 5. 核心代码结构

```text
src/main/java/com/example/multiagent
├── agent
│   ├── BaseAgent.java
│   ├── TechSupportAgent.java
│   ├── ProductAgent.java
│   ├── SalesAgent.java
│   ├── OrchestratorAgent.java
│   └── SummaryAgent.java
├── controller
│   └── CustomerServiceController.java
├── model
│   ├── TaskPlan.java
│   ├── WorkerResult.java
│   └── CustomerResponse.java
├── service
│   └── CustomerService.java
└── tools
    └── CustomerServiceTools.java
```

---

## 6. 配置说明

`src/main/resources/application.yml` 中主要配置：
- `spring.ai.openai.api-key`
- `spring.ai.openai.base-url`
- `spring.ai.openai.chat.options.model`
- `spring.ai.openai.chat.options.temperature`

默认 temperature 为 `0.3`，用于提升多 Agent 输出稳定性。

---

## 7. 注意事项

- 当前使用 **Spring AI 2.0.0-M3**（2.0 线可用版本）
- LLM 可能返回非 JSON，项目内已加入基础降级处理
- 生产环境建议将会话记忆从内存迁移到 Redis 等持久化存储

## 8. 推荐工具

[AI API 中转站导航与平台推荐](https://routerhub.cc.cd)

[上云决策入口](https://wuqiongyun.dpdns.org)
