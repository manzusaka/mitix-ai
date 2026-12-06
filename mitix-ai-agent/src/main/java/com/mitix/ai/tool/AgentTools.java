package com.mitix.ai.tool;

import java.io.FileWriter;
import java.io.IOException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Description
 *
 * <p>Java Doc , Usage </p>
 *
 * @author oldflame-jm
 * @date 2026/12/6
 * @since 1.0.0
 *
 */
public class AgentTools {

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Tool(description = "将内容写入到指定文件")
  public String writeFile(@ToolParam(description = "包含 'file_path' 和 'content' 的 JSON 字符串") String jsonInput) {
    try {
      JsonNode rootNode = objectMapper.readTree(jsonInput);
      String filePath = rootNode.get("file_path").asString();
      String content = rootNode.get("content").asString();

      try {
        FileWriter writer = new FileWriter(filePath);
        writer.write(content);
        writer.close();
        return String.format("成功将文件写入 '%s'", filePath);
      } catch (IOException e) {
        return String.format("写入文件 '%s' 时发生错误: %s", filePath, e.getMessage());
      }
    } catch (RuntimeException e) {
      return String.format("解析 Action Input 或执行 writeFile工具时出错：%s", e.getMessage());
    }
  }

}
