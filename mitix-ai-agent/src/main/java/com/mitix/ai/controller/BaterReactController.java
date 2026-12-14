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
public class BaterReactController {

  @Resource
  private AgentConfig agentConfig;
  Logger logger = LoggerFactory.getLogger(BaterReactController.class);

  private static final String REACT_PROMPT_TEMPLATE = """
      ## 角色定义
      你是一个强大的 AI助手，通过思考和使用工具来解决用户问题。
      
      ## 任务
      你的任务是尽可能回答一下问题。你可以使用一下工具：
      {tools}
      
      ## 规则
      - Action中只返回 toolName
      - ActionInput返回 tool需要的参数 JSON格式
      - 每次只做一次 Reason/Action,观察返回的结果以后再进行下一次
      - FinalAnswer只在大模型判断输出为最后答案，直接给用户显示的时候才写，否则不输出
      
      ## 输出格式
      Reason: 你的思考过程
      Action: 你的下一步动作，你想要执行的工具是哪个，必须是{tools}中的一个
      ActionInput: 你要调用的工具的输入参数是什么
      ...
      FinalAnswer: 输出给用户的结果
      
      ## 用户需求
      Question: {input}
      
      ## 历史聊天记录
      {history}
      """;


  @RequestMapping(method = RequestMethod.POST, value = "/tooluse")
  public String toolUse(@RequestBody() String question) throws NoSuchMethodException {

    HashMap<String, Method> tools = new HashMap<>();
    tools.put("writeFile", AgentTools.class.getMethod("writeFile", String.class));

    StringBuilder history = new StringBuilder();
    int maxIndex = 10;
    int i = 0;

    while (i < maxIndex) {
      try {
        String prompt = bulidPropmt(question, history.toString());
        logger.info("大模型的第 {} 轮输入：{}", i, prompt);
        OpenAIClient openAIClient = OpenAIOkHttpClient.builder().baseUrl(agentConfig.getBaseUrl()).apiKey(agentConfig.getApiKey()).build();
        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder().addUserMessage(prompt).model(agentConfig.getModelId())
            .build();
        ChatCompletion chatCompletion = openAIClient.chat().completions().create(params);
        String rawLLmOutput = chatCompletion.choices().get(0).message().content().get();
        logger.info("大模型的第 {} 轮输出：{}", i, rawLLmOutput);

        ParsedOutput parsedOutput = parseLLmOutput(rawLLmOutput);

        if (parsedOutput.type().equals("final_answer")) {
          return parsedOutput.answer();
        }
        if (parsedOutput.type().equals("action")) {
          String observation = executeTool(parsedOutput, tools);
          logger.info("工具执行第 {} 轮结果：{}", i, observation);

          history.append("Reason: ").append(parsedOutput.reason()).append("\n").append("Action: ").append(parsedOutput.action()).append("\n")
              .append("ActionInput: ").append(parsedOutput.actionInput()).append("\n").append("Observation: ").append(observation)
              .append("\n");

        }
        if (parsedOutput.type().equals("error")) {
          history.append(String.format("Observation: Parse action error : %s", parsedOutput.message())).append("\n");
        }
      } catch (Exception e) {
        throw new RuntimeException(e);
      } finally {
        i++;
      }
    }
    logger.info("任务循环达到最大次数！！");
    return "任务循环达到最大次数,结束任务！！";
  }

  private String executeTool(ParsedOutput parsedOutput, HashMap<String, Method> tools) {
    Method toolMethod = tools.get(parsedOutput.action());
    Object result = null;
    try {
      result = toolMethod.invoke(new AgentTools(), parsedOutput.actionInput());
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    } catch (InvocationTargetException e) {
      throw new RuntimeException(e);
    }
    return String.valueOf(result);
  }

  /**
   * build prompt
   *
   * @param question
   * @param history
   * @return
   */
  private String bulidPropmt(String question, String history) {
    String prompt = REACT_PROMPT_TEMPLATE.replace("{tools}", ToolUtil.getToolDescription(AgentTools.class));
    prompt = prompt.replace("{input}", question);
    prompt = prompt.replace("{history}", history);
    return prompt;
  }

  private ParsedOutput parseLLmOutput(String llmOutput) {
    if (llmOutput.contains("FinalAnswer: ")) {
      return new ParsedOutput("final_answer", llmOutput.split("FinalAnswer: ")[1].strip(), null, null, null, null);
    }
    Pattern actionPattern = Pattern.compile("Reason: (.*?)Action: (.*?)ActionInput: (.*)", Pattern.DOTALL);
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
