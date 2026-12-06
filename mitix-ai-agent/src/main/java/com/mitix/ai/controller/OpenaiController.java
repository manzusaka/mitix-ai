package com.mitix.ai.controller;

import com.mitix.ai.configuration.config.AgentConfig;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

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
@RestController()
@RequestMapping("/openai")
public class OpenaiController {

  @Resource
  private AgentConfig agentConfig;

  @RequestMapping(value = "/message", method = RequestMethod.POST)
  public String baseChat(@RequestBody() String message) {
    OpenAIClient openAIClient = OpenAIOkHttpClient.builder().baseUrl(agentConfig.getBaseUrl()).apiKey(agentConfig.getApiKey()).build();
    String promot = message;
    ChatCompletionCreateParams params = ChatCompletionCreateParams.builder().addUserMessage(promot).model(agentConfig.getModelId()).build();
    ChatCompletion chatCompletion = openAIClient.chat().completions().create(params);
    return chatCompletion.choices().get(0).message().content().get();
  }

}
