package com.mitix.ai.reactagent.agent.tool;

import com.mitix.ai.reactagent.agent.ReActTool;
import java.math.BigDecimal;

/**
 * 四则运算工具，支持 + - * /、括号与小数。
 */
public final class CalculatorTool implements ReActTool {

  @Override
  public String name() {
    return "calculator";
  }

  @Override
  public String description() {
    return "计算四则运算表达式，支持 + - * / 和括号，例如 (2+3)*4";
  }

  @Override
  public String execute(String input) {
    String expression = input == null ? "" : input.replaceAll("[\\s,，]", "");
    if (expression.isEmpty()) {
      throw new IllegalArgumentException("表达式不能为空");
    }
    double value = new Parser(expression).parse();
    if (Double.isNaN(value) || Double.isInfinite(value)) {
      throw new ArithmeticException("计算结果不是有效数值");
    }
    if (value == Math.rint(value) && Math.abs(value) < 1e15) {
      return String.valueOf((long) value);
    }
    return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
  }

  /** 递归下降解析器。 */
  private static final class Parser {

    private final String text;
    private int pos;

    private Parser(String text) {
      this.text = text;
    }

    private double parse() {
      double value = expression();
      if (pos < text.length()) {
        throw new IllegalArgumentException("无法解析字符: " + text.charAt(pos));
      }
      return value;
    }

    private double expression() {
      double value = term();
      while (true) {
        if (eat('+')) {
          value += term();
        } else if (eat('-')) {
          value -= term();
        } else {
          return value;
        }
      }
    }

    private double term() {
      double value = factor();
      while (true) {
        if (eat('*')) {
          value *= factor();
        } else if (eat('/')) {
          double divisor = factor();
          if (divisor == 0) {
            throw new ArithmeticException("除数不能为 0");
          }
          value /= divisor;
        } else {
          return value;
        }
      }
    }

    private double factor() {
      if (eat('+')) {
        return factor();
      }
      if (eat('-')) {
        return -factor();
      }
      if (eat('(')) {
        double value = expression();
        if (!eat(')')) {
          throw new IllegalArgumentException("缺少右括号");
        }
        return value;
      }
      return number();
    }

    private double number() {
      int start = pos;
      while (pos < text.length()
          && (Character.isDigit(text.charAt(pos)) || text.charAt(pos) == '.')) {
        pos++;
      }
      if (start == pos) {
        throw new IllegalArgumentException("位置 " + pos + " 处期望数字");
      }
      return Double.parseDouble(text.substring(start, pos));
    }

    private boolean eat(char expected) {
      if (pos < text.length() && text.charAt(pos) == expected) {
        pos++;
        return true;
      }
      return false;
    }
  }
}
