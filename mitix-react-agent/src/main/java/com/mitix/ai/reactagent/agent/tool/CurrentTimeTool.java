package com.mitix.ai.reactagent.agent.tool;

import com.mitix.ai.reactagent.agent.ReActTool;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * 当前北京时间工具。
 */
public final class CurrentTimeTool implements ReActTool {

  private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
  private static final DateTimeFormatter FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss EEEE", Locale.SIMPLIFIED_CHINESE);

  @Override
  public String name() {
    return "current_time";
  }

  @Override
  public String description() {
    return "获取当前的北京时间，输入可以为空";
  }

  @Override
  public String execute(String input) {
    return ZonedDateTime.now(ZONE).format(FORMATTER);
  }
}
