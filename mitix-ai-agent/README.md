# ReAct 智能体学习示例

本模块使用 Spring Boot 和 OpenAI Java SDK，演示普通模型对话，以及手动实现的 ReAct（推理、行动与观察）循环。

## 代码要点

- `OpenaiController`：接收文本，调用配置的模型并返回回复。
- `ReactController`：将用户问题和工具描述放入提示词，解析模型输出；遇到 `Action` 时调用工具，把结果追加到上下文中继续请求，直到得到 `FinalAnswer` 或循环达到六次。
- `AgentTools`：提供 `writeFile` 工具，接收包含 `file_path` 和 `content` 的 JSON 字符串并写入文件。
- `Tool`、`ToolParam` 和 `ToolUtil`：通过注解和反射生成工具描述，供模型选择工具。
- `ParsedOutput`：记录解析出的最终答案、工具调用或解析错误。

这是学习示例：模型输出依赖约定格式，文件写入使用模型提供的路径，运行时应仅在可信环境中使用。

## 配置与运行

需要 JDK 21 和 Maven。在 `src/main/resources/application.yaml` 中配置模型服务地址与模型 ID，并通过环境变量提供密钥：

```bash
export ARK_API_KEY=你的密钥
mvn -pl mitix-ai-dependencies -am install
mvn -pl mitix-ai-agent -am test
mvn -f mitix-ai-agent/pom.xml spring-boot:run
```

服务默认监听 `18080` 端口。两个接口均接收纯文本请求体：

```bash
curl -X POST http://localhost:18080/openai/message \
  -H 'Content-Type: text/plain' \
  --data '你好，请介绍一下 ReAct'

curl -X POST http://localhost:18080/openai/writefile \
  -H 'Content-Type: text/plain' \
  --data '将 hello 写入当前目录的 hello.txt'
```

`/openai/writefile` 返回解析结果的字符串表示，模型可能调用文件写入工具；实际调用需要可用的模型服务和密钥。
