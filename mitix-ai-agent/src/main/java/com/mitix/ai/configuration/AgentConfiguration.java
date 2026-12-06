package com.mitix.ai.configuration;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.mitix.ai.configuration.config.AgentConfig;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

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
@EnableConfigurationProperties(AgentConfig.class)
public class AgentConfiguration {

  @Resource
  private AgentConfig agentConfig;

  //DashScopeApi dashScopeApi = DashScopeApi.builder().apiKey(agentConfig.getApiKey()).baseUrl(agentConfig.getBaseUrl()).build();

  //ChatModel chatModel = DashScopeChatModel.builder().dashScopeApi(dashScopeApi).build();

}
