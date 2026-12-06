package com.mitix.ai.reactagent.agent;

/**
 * ReAct 智能体可调用的工具。
 */
public interface ReActTool {

  /** 工具名称，模型在 Action 中返回该值。 */
  String name();

  /** 工具用途说明，会写入提示词帮助模型选择工具。 */
  String description();

  /**
   * 执行工具。
   *
   * @param input 模型给出的 Action Input
   * @return 作为 Observation 返回给模型的结果
   */
  String execute(String input);
}
