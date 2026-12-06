package com.mitix.ai.controller;

import com.mitix.ai.configuration.config.AgentConfig;
import com.mitix.ai.tool.AgentTools;
import com.mitix.ai.tool.ToolUtil;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import jakarta.annotation.Resource;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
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
public class ReactController {

  @Resource
  private AgentConfig agentConfig;
  Logger logger = LoggerFactory.getLogger(ReactController.class);

  private static final String REACT_PROMPT_TEMPLATE = """
      ## 角色定义
      你是一个强大的 AI助手，通过思考和使用工具来解决用户问题。
      
      ## 任务
      你的任务是尽可能回答一下问题。你可以使用一下工具：
      {tools}
      
      ## 规则
      - Action中只返回 toolName
      - ActionInput返回 tool需要的参数 JSON格式
      - FinalAnswer只在大模型判断输出为最后答案，直接给用户显示的时候才写，否则不输出
      
      ## 输出格式
      Reson: 你的思考过程
      Action: 你的下一步动作，你想要执行的工具是哪个，必须是{tools}中的一个
      ActionInput: 你要调用的工具的输入参数是什么
      ...
      FinalAnswer: 输出给用户的结果
      
      ## 用户需求
      Question: {input}
      
      ## 历史聊天记录
      """;

  @RequestMapping(method = RequestMethod.POST, value = "/writefile")
  public String toolUse(@RequestBody() String message) throws NoSuchMethodException {

    HashMap<String, Method> tools = new HashMap<>();
    tools.put("writeFile", AgentTools.class.getMethod("writeFile", String.class));

    OpenAIClient openAIClient = OpenAIOkHttpClient.builder().baseUrl(agentConfig.getBaseUrl()).apiKey(agentConfig.getApiKey()).build();
    String systemPrompt = REACT_PROMPT_TEMPLATE.replace("{tools}", ToolUtil.getToolDescription(AgentTools.class));
    StringBuilder userPrompt = new StringBuilder(systemPrompt.replace("{input}", message));
    logger.info(userPrompt.toString());

    ChatCompletionCreateParams params = ChatCompletionCreateParams.builder().addUserMessage(userPrompt.toString())
        .model(agentConfig.getModelId()).build();
    ChatCompletion chatCompletion = openAIClient.chat().completions().create(params);
    String rawLLmOutput = chatCompletion.choices().get(0).message().content().get();

    ParsedOutput parsedOutput = parseLLmOutput(rawLLmOutput);
    logger.info(parsedOutput.toString());
    int chatIndex = 0;
    while (chatIndex < 6 && !parsedOutput.type().equals("final_answer")) {
      StringBuilder history = new StringBuilder();
      if (parsedOutput.type().equals("action")) {
        Method toolMethod = tools.get(parsedOutput.action());
        Object result = null;
        try {
          result = toolMethod.invoke(new AgentTools(), parsedOutput.actionInput());
        } catch (IllegalAccessException e) {
          throw new RuntimeException(e);
        } catch (InvocationTargetException e) {
          throw new RuntimeException(e);
        }
        history.append("History").append(chatIndex).append(": \n");
        history.append("Reson: ").append(parsedOutput.reason()).append("\n").append("Action: ").append(parsedOutput.action()).append("\n")
            .append("ActionInput: ").append(parsedOutput.actionInput()).append("\n").append("FinalAnswer: ").append(parsedOutput.answer())
            .append("\n");
        if (result != null) {
          history.append("AgentOutPut: ").append(result.toString()).append("\n");
        }
      } else {
        history.append("History").append(chatIndex).append(": \n");
        history.append("llmError: ").append(parsedOutput.message()).append("\n");
      }
      userPrompt.append(history);
      logger.info(userPrompt.toString());
      ChatCompletionCreateParams params1 = ChatCompletionCreateParams.builder().addUserMessage(userPrompt.toString())
          .model(agentConfig.getModelId()).build();

      ChatCompletion chatCompletion1 = openAIClient.chat().completions().create(params1);
      rawLLmOutput = chatCompletion1.choices().get(0).message().content().get();
      parsedOutput = parseLLmOutput(rawLLmOutput);
      logger.info(parsedOutput.toString());
      chatIndex++;
    }
    return parsedOutput.toString();
  }

  private ParsedOutput parseLLmOutput(String llmOutput) {
    if (llmOutput.contains("FinalAnswer: ")) {
      return new ParsedOutput("final_answer", llmOutput.split("FinalAnswer: ")[1].strip(), null, null, null, null);
    }
    Pattern actionPattern = Pattern.compile("Reson: (.*?)Action:(.*?)ActionInput:(.*)", Pattern.DOTALL);
    Matcher matcher = actionPattern.matcher(llmOutput);

    if (matcher.find()) {
      String reason = matcher.group(1).trim();
      String action = matcher.group(2).trim();
      String actionInput = matcher.group(3).trim();

      if (actionInput.startsWith("'''json")) {
        actionInput = actionInput.substring(7);
      }
      if (actionInput.endsWith("'''")) {
        actionInput = actionInput.substring(0, -3);
      }
      actionInput = actionInput.trim();
      return new ParsedOutput("action", null, reason, action, actionInput, null);
    }
    return new ParsedOutput("error", null, null, null, null, String.format("解析 LLM输出失败：%s", llmOutput));
  }
}
