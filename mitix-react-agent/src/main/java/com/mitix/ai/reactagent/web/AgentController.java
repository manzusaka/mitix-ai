package com.mitix.ai.reactagent.web;

import com.mitix.ai.reactagent.agent.AgentNotConfiguredException;
import com.mitix.ai.reactagent.agent.ReActAgent;
import com.mitix.ai.reactagent.agent.ReActResult;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * ReAct 智能体 HTTP 接口。
 */
@RestController
@RequestMapping("/api/agent")
public class AgentController {

  private final ReActAgent agent;

  public AgentController(ReActAgent agent) {
    this.agent = agent;
  }

  @PostMapping("/chat")
  public ReActResult chat(@RequestBody ChatRequest request) {
    String question = request == null ? null : request.question();
    if (question == null || question.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "question 不能为空");
    }
    return agent.run(question.trim());
  }

  @ExceptionHandler(AgentNotConfiguredException.class)
  public ResponseEntity<Map<String, String>> handleNotConfigured(AgentNotConfiguredException e) {
    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
        .body(Map.of("error", e.getMessage()));
  }

  public record ChatRequest(String question) {
  }
}
