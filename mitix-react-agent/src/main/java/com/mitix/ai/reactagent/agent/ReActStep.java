package com.mitix.ai.reactagent.agent;

/**
 * 一次「思考-行动-观察」循环的记录。
 */
public record ReActStep(int step, String action, String actionInput, String observation) {
}
