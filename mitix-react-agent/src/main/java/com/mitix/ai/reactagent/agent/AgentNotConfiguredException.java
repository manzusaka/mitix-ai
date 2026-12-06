package com.mitix.ai.reactagent.agent;

/**
 * 未配置可用的大模型时抛出。
 */
public class AgentNotConfiguredException extends RuntimeException {

  public AgentNotConfiguredException(String message) {
    super(message);
  }
}
