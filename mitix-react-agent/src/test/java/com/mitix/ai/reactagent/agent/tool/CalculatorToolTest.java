package com.mitix.ai.reactagent.agent.tool;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class CalculatorToolTest {

  private final CalculatorTool tool = new CalculatorTool();

  @Test
  void shouldRespectOperatorPrecedence() {
    assertThat(tool.execute("2+3*4")).isEqualTo("14");
  }

  @Test
  void shouldSupportParentheses() {
    assertThat(tool.execute("(2+3)*4")).isEqualTo("20");
  }

  @Test
  void shouldSupportDecimals() {
    assertThat(tool.execute("7/2")).isEqualTo("3.5");
  }

  @Test
  void shouldIgnoreSpacesAndChineseCommas() {
    assertThat(tool.execute(" 1，000 + 1 ")).isEqualTo("1001");
  }

  @Test
  void shouldRejectInvalidExpression() {
    assertThatThrownBy(() -> tool.execute("1+abc"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void shouldRejectDivisionByZero() {
    assertThatThrownBy(() -> tool.execute("1/0"))
        .isInstanceOf(ArithmeticException.class);
  }
}
