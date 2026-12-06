package com.mitix.ai.reactagent.agent;

import dev.langchain4j.model.chat.ChatModel;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 基于文本协议实现的 ReAct 智能体。
 *
 * <p>每一轮让模型输出 Thought / Action / Action Input，执行工具后把 Observation
 * 追加到草稿中继续下一轮；模型输出 Final Answer 时结束。
 */
public class ReActAgent {

  private static final Pattern ACTION_PATTERN = Pattern.compile("(?im)^\\s*Action\\s*:\\s*(.+?)\\s*$");
  private static final Pattern ACTION_INPUT_PATTERN =
      Pattern.compile("(?im)^\\s*Action Input\\s*:\\s*(.+?)\\s*$");
  private static final Pattern FINAL_ANSWER_PATTERN =
      Pattern.compile("(?i)Final Answer\\s*:\\s*");

  private final ChatModel chatModel;
  private final Map<String, ReActTool> tools;
  private final int maxSteps;

  public ReActAgent(ChatModel chatModel, List<ReActTool> tools, int maxSteps) {
    this.chatModel = chatModel;
    this.tools = new LinkedHashMap<>();
    tools.forEach(tool -> this.tools.put(tool.name(), tool));
    this.maxSteps = Math.max(1, maxSteps);
  }

  public ReActResult run(String question) {
    if (question == null || question.isBlank()) {
      throw new IllegalArgumentException("question 不能为空");
    }

    List<ReActStep> steps = new ArrayList<>();
    StringBuilder scratchpad = new StringBuilder();

    for (int step = 1; step <= maxSteps; step++) {
      String prompt = buildPrompt(question, scratchpad.toString());
      String output = chatModel.chat(prompt);

      String finalAnswer = extractFinalAnswer(output);
      if (finalAnswer != null) {
        return new ReActResult(question, finalAnswer, true, List.copyOf(steps));
      }

      String action = extract(ACTION_PATTERN, output);
      String actionInput = extract(ACTION_INPUT_PATTERN, output);
      if (action == null || actionInput == null) {
        // 模型没有按协议输出 Action，也没有 Final Answer，直接把它当作答案。
        return new ReActResult(question, output.trim(), true, List.copyOf(steps));
      }

      String observation = executeTool(normalizeToolName(action), actionInput);
      steps.add(new ReActStep(step, normalizeToolName(action), actionInput, observation));
      scratchpad.append(output.trim()).append('\n')
          .append("Observation: ").append(observation).append('\n');
    }

    return new ReActResult(
        question,
        "已达到最大推理步数（" + maxSteps + "），未能得到最终答案。",
        false,
        List.copyOf(steps));
  }

  private String executeTool(String toolName, String input) {
    ReActTool tool = tools.get(toolName);
    if (tool == null) {
      return "工具不存在: " + toolName + "。可用工具: " + tools.keySet();
    }
    try {
      return tool.execute(input);
    } catch (Exception e) {
      return "工具执行失败: " + e.getMessage();
    }
  }

  private String buildPrompt(String question, String scratchpad) {
    StringBuilder prompt = new StringBuilder();
    prompt.append("你是一个 ReAct 智能体，需要先思考再决定是否调用工具，最后给出答案。\n\n");
    prompt.append("可用工具：\n");
    tools.values().forEach(tool ->
        prompt.append("- ").append(tool.name()).append(": ").append(tool.description()).append('\n'));
    prompt.append('\n');
    prompt.append("严格按照以下格式输出，每次只输出一个步骤：\n");
    prompt.append("Thought: 你的思考过程\n");
    prompt.append("Action: 工具名称（必须是上面列出的工具之一）\n");
    prompt.append("Action Input: 工具输入\n");
    prompt.append("\n");
    prompt.append("收到 Observation 后继续输出 Thought / Action / Action Input，");
    prompt.append("直到可以回答时输出：\n");
    prompt.append("Thought: 我已经知道答案\n");
    prompt.append("Final Answer: 最终答案\n\n");
    prompt.append("注意：不要自己编造 Observation，Observation 由系统提供。\n\n");
    if (!scratchpad.isBlank()) {
      prompt.append("历史推理与观察：\n").append(scratchpad).append('\n');
    }
    prompt.append("用户问题：").append(question);
    return prompt.toString();
  }

  private static String extract(Pattern pattern, String output) {
    if (output == null) {
      return null;
    }
    Matcher matcher = pattern.matcher(output);
    return matcher.find() ? matcher.group(1).trim() : null;
  }

  private static String extractFinalAnswer(String output) {
    if (output == null) {
      return null;
    }
    Matcher matcher = FINAL_ANSWER_PATTERN.matcher(output);
    if (!matcher.find()) {
      return null;
    }
    String answer = output.substring(matcher.end()).trim();
    return answer.isEmpty() ? null : answer;
  }

  private static String normalizeToolName(String action) {
    return action.trim().replace("`", "").toLowerCase();
  }
}
