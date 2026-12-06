# mitix-react-agent

基于 Spring Boot + LangChain4j 的 ReAct 智能体子模块。

- JDK：21
- Spring Boot 版本：跟随父工程，由 `mitix-ai-dependencies` 中的 `spring-boot-dependencies`（3.5.16）统一管理
- 依赖版本：通过 `<scope>import</scope>` 引入 `com.mitix.ai:mitix-ai-dependencies` BOM

## 目录结构

```
mitix-react-agent
├── pom.xml
└── src
    ├── main
    │   ├── java/com/mitix/ai/reactagent
    │   │   ├── ReactAgentApplication.java   # 启动类
    │   │   ├── agent                        # ReAct 循环、工具接口与执行记录
    │   │   ├── config                       # 模型与工具装配
    │   │   └── web                          # REST 接口
    │   └── resources/application.yml
    └── test                                  # 单元测试与上下文加载测试
```

## 构建与测试

在仓库根目录执行：

```bash
mvn -pl mitix-react-agent -am clean test
```

## 运行

```bash
export MITIX_AGENT_API_KEY=你的密钥
mvn -pl mitix-react-agent -am spring-boot:run
```

未配置 `MITIX_AGENT_API_KEY` 时应用仍可启动，但调用接口会返回 503 并提示配置方式。

## 配置项

| 配置 | 环境变量 | 默认值 |
| --- | --- | --- |
| `mitix.react-agent.base-url` | `MITIX_AGENT_BASE_URL` | `https://api.openai.com/v1` |
| `mitix.react-agent.api-key` | `MITIX_AGENT_API_KEY` | 空 |
| `mitix.react-agent.model-name` | `MITIX_AGENT_MODEL` | `gpt-4o-mini` |
| `mitix.react-agent.temperature` | - | `0.2` |
| `mitix.react-agent.timeout` | - | `60s` |
| `mitix.react-agent.max-retries` | - | `1` |
| `mitix.react-agent.max-steps` | - | `6` |

## 接口

```bash
curl -X POST http://localhost:8080/api/agent/chat \
  -H 'Content-Type: application/json' \
  -d '{"question":"(2+3)*4 等于多少？"}'
```

响应包含最终答案与工具调用轨迹：

```json
{
  "question": "(2+3)*4 等于多少？",
  "answer": "(2+3)*4 = 20",
  "answered": true,
  "steps": [
    {
      "step": 1,
      "action": "calculator",
      "actionInput": "(2+3)*4",
      "observation": "20"
    }
  ]
}
```

## 内置工具

- `calculator`：四则运算，支持括号与小数
- `current_time`：当前北京时间

新增工具只需实现 `ReActTool` 并注册为 Spring Bean。
