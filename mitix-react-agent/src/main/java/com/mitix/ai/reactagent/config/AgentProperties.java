package com.mitix.ai.reactagent.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * mitix-react-agent 配置项。
 */
@ConfigurationProperties(prefix = "mitix.react-agent")
public class AgentProperties {

  /** OpenAI 兼容接口地址。 */
  private String baseUrl = "https://api.openai.com/v1";

  /** 接口密钥，为空时模块仍可启动，但 /api/agent/chat 返回 503。 */
  private String apiKey = "";

  /** 模型名称。 */
  private String modelName = "gpt-4o-mini";

  /** 采样温度。 */
  private Double temperature = 0.2;

  /** 单次请求超时时间。 */
  private Duration timeout = Duration.ofSeconds(60);

  /** 请求失败重试次数。 */
  private Integer maxRetries = 1;

  /** ReAct 最大推理步数。 */
  private int maxSteps = 6;

  public String getBaseUrl() {
    return baseUrl;
  }

  public void setBaseUrl(String baseUrl) {
    this.baseUrl = baseUrl;
  }

  public String getApiKey() {
    return apiKey;
  }

  public void setApiKey(String apiKey) {
    this.apiKey = apiKey;
  }

  public String getModelName() {
    return modelName;
  }

  public void setModelName(String modelName) {
    this.modelName = modelName;
  }

  public Double getTemperature() {
    return temperature;
  }

  public void setTemperature(Double temperature) {
    this.temperature = temperature;
  }

  public Duration getTimeout() {
    return timeout;
  }

  public void setTimeout(Duration timeout) {
    this.timeout = timeout;
  }

  public Integer getMaxRetries() {
    return maxRetries;
  }

  public void setMaxRetries(Integer maxRetries) {
    this.maxRetries = maxRetries;
  }

  public int getMaxSteps() {
    return maxSteps;
  }

  public void setMaxSteps(int maxSteps) {
    this.maxSteps = maxSteps;
  }
}
