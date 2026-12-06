package com.mitix.ai.configuration.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Description
 *
 * <p>Java Doc , Usage </p>
 *
 * @author oldflame-jm
 * @date 2026/12/6
 * @since 1.0.0
 *
 */
@Component
@ConfigurationProperties(prefix = "app.agent-api")
public class AgentConfig {

  private String baseUrl = "";
  private String apiKey = "";
  private String modelId = "";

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

  public String getModelId() {
    return modelId;
  }

  public void setModelId(String modelId) {
    this.modelId = modelId;
  }
}
