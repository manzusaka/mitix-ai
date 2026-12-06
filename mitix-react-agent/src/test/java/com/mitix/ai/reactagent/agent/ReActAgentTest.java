package com.mitix.ai.reactagent.agent;

import static org.assertj.core.api.Assertions.assertThat;

import com.mitix.ai.reactagent.agent.tool.CalculatorTool;
import dev.langchain4j.model.chat.ChatModel;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReActAgentTest {

  @Test
  void shouldExecuteToolThenReturnFinalAnswer() {
    ChatModel model = new ScriptedChatModel(
        "Thought: 需要计算\nAction: calculator\nAction Input: (2+3)*4",
        "Thought: 已经得到结果\nFinal Answer: (2+3)*4 = 20");

    ReActResult result =
        new ReActAgent(model, List.of(new CalculatorTool()), 5).run("(2+3)*4 等于多少？");

    assertThat(result.answered()).isTrue();
    assertThat(result.answer()).isEqualTo("(2+3)*4 = 20");
    assertThat(result.steps()).hasSize(1);
    assertThat(result.steps().getFirst().action()).isEqualTo("calculator");
    assertThat(result.steps().getFirst().observation()).isEqualTo("20");
  }

  @Test
  void shouldReturnObservationWhenToolMissing() {
    ChatModel model = new ScriptedChatModel(
        "Thought: 查询天气\nAction: weather\nAction Input: 北京",
        "Final Answer: 暂时无法查询天气");

    ReActResult result = new ReActAgent(model, List.of(new CalculatorTool()), 5).run("北京天气如何？");

    assertThat(result.answered()).isTrue();
    assertThat(result.steps()).hasSize(1);
    assertThat(result.steps().getFirst().observation()).contains("工具不存在: weather");
  }

  @Test
  void shouldStopWhenMaxStepsReached() {
    ChatModel model = new ScriptedChatModel(
        "Thought: 再算一次\nAction: calculator\nAction Input: 1+1",
        "Thought: 再算一次\nAction: calculator\nAction Input: 1+1",
        "Thought: 再算一次\nAction: calculator\nAction Input: 1+1");

    ReActResult result = new ReActAgent(model, List.of(new CalculatorTool()), 2).run("循环计算");

    assertThat(result.answered()).isFalse();
    assertThat(result.steps()).hasSize(2);
    assertThat(result.answer()).contains("最大推理步数");
  }

  @Test
  void shouldTreatPlainTextAsAnswer() {
    ChatModel model = new ScriptedChatModel("你好，我可以直接回答这个问题。");

    ReActResult result = new ReActAgent(model, List.of(), 3).run("打个招呼");

    assertThat(result.answered()).isTrue();
    assertThat(result.answer()).isEqualTo("你好，我可以直接回答这个问题。");
    assertThat(result.steps()).isEmpty();
  }

  /**
   * 按脚本依次返回模型输出，便于在没有真实大模型的情况下测试 ReAct 循环。
   */
  private static final class ScriptedChatModel implements ChatModel {

    private final Deque<String> responses;

    private ScriptedChatModel(String... responses) {
      this.responses = new ArrayDeque<>(new ArrayList<>(List.of(responses)));
    }

    @Override
    public String chat(String userMessage) {
      String response = responses.pollFirst();
      if (response == null) {
        throw new IllegalStateException("脚本已耗尽，收到额外调用");
      }
      return response;
    }
  }
}
