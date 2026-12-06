package com.mitix.ai.reactagent.config;

import com.mitix.ai.reactagent.agent.AgentNotConfiguredException;
import com.mitix.ai.reactagent.agent.ReActAgent;
import com.mitix.ai.reactagent.agent.ReActTool;
import com.mitix.ai.reactagent.agent.tool.CalculatorTool;
import com.mitix.ai.reactagent.agent.tool.CurrentTimeTool;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import java.util.Comparator;
import java.util.List;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * ReAct 智能体相关 Bean 的装配。
 */
@Configuration
@EnableConfigurationProperties(AgentProperties.class)
public class AgentConfig {

  @Bean
  public ChatModel chatModel(AgentProperties properties) {
    if (!StringUtils.hasText(properties.getApiKey())) {
      return new UnconfiguredChatModel();
    }
    return OpenAiChatModel.builder()
        .baseUrl(properties.getBaseUrl())
        .apiKey(properties.getApiKey())
        .modelName(properties.getModelName())
        .temperature(properties.getTemperature())
        .timeout(properties.getTimeout())
        .maxRetries(properties.getMaxRetries())
        .build();
  }

  @Bean
  public ReActTool calculatorTool() {
    return new CalculatorTool();
  }

  @Bean
  public ReActTool currentTimeTool() {
    return new CurrentTimeTool();
  }

  @Bean
  public ReActAgent reActAgent(ChatModel chatModel, List<ReActTool> tools, AgentProperties properties) {
    List<ReActTool> orderedTools = tools.stream()
        .sorted(Comparator.comparing(ReActTool::name))
        .toList();
    return new ReActAgent(chatModel, orderedTools, properties.getMaxSteps());
  }

  /**
   * 未配置密钥时的占位模型，保证应用可以正常启动。
   */
  static final class UnconfiguredChatModel implements ChatModel {

    @Override
    public String chat(String userMessage) {
      throw new AgentNotConfiguredException(
          "未配置大模型：请设置环境变量 MITIX_AGENT_API_KEY，"
              + "或在 application.yml 中配置 mitix.react-agent.api-key。");
    }
  }
}
