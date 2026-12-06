package com.mitix.ai;


import dev.langchain4j.model.openai.OpenAiChatModel;

/**
 * Description
 *
 * <p>Java Doc , Usage </p>
 *
 * @author oldflame-jm
 * @date 2026/1/31
 * @since 1.0.0
 */
public class ChatAll {


  public String aliChat(String message) {
    String apiKey = requiredEnvironmentVariable("ALI_API_KEY");
    String baseUrl = requiredEnvironmentVariable("ALI_BASE_URL");

    OpenAiChatModel model = OpenAiChatModel.builder().apiKey(apiKey).baseUrl(baseUrl).modelName("qwen3.7-plus").build();
    return model.chat(message);
  }

  private static String requiredEnvironmentVariable(String name) {
    String value = System.getenv(name);
    if (value == null || value.isBlank()) {
      throw new IllegalStateException("Missing required environment variable: " + name);
    }
    return value;
  }

  public String aliImageChat(String message) {
    return "";
  }


  public String ollamaChat(String message) {
    String apiKey = System.getenv("ALI_API_KEY");
    String baseUrl = System.getenv("ALI_BASE_URL");

    System.out.println("apiKey:" + apiKey + ",baseUrl:" + baseUrl);

    OpenAiChatModel model = OpenAiChatModel.builder().apiKey(apiKey).baseUrl(baseUrl).modelName("qwen-plus").build();

    return model.chat(message);
  }


  public static void main(String[] args) {
    ChatAll chatAll = new ChatAll();
    System.out.println(chatAll.aliChat("晚上有什么好吃的?"));

  }

}
