package com.mitix.ai.reactagent.agent;

import java.util.List;

/**
 * ReAct 智能体的执行结果。
 *
 * @param question 原始问题
 * @param answer   最终答案
 * @param answered 是否正常得到答案（false 表示达到最大推理步数等异常终止）
 * @param steps    工具调用轨迹
 */
public record ReActResult(String question, String answer, boolean answered, List<ReActStep> steps) {
}
