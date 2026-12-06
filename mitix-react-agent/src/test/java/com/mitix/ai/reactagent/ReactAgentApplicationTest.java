package com.mitix.ai.reactagent;

import static org.assertj.core.api.Assertions.assertThat;

import com.mitix.ai.reactagent.agent.ReActAgent;
import dev.langchain4j.model.chat.ChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest
class ReactAgentApplicationTest {

  @Autowired
  private ApplicationContext context;

  @Test
  void contextLoadsWithUnconfiguredModel() {
    assertThat(context.getBean(ChatModel.class)).isNotNull();
    assertThat(context.getBean(ReActAgent.class)).isNotNull();
  }
}
