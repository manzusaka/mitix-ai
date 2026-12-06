package com.mitix.ai.tool;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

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
public class ToolUtil {

  public static String getToolDescription(Class<?> clazz) {
    List<String> formattedToolList = new ArrayList<>();
    for (Method declaredMethod : clazz.getDeclaredMethods()) {
      if (declaredMethod.isAnnotationPresent(Tool.class)) {
        Tool toolAnnotation = declaredMethod.getAnnotation(Tool.class);
        String toolName = declaredMethod.getName();
        String toolDescription = toolAnnotation.description();
        String paramDescription = declaredMethod.getParameters()[0].getAnnotation(ToolParam.class).description();
        String formattedTool = String.format("- toolName = %s, toolDescription = %s, paramDescription = %s ", toolName, toolDescription,
            paramDescription);
        formattedToolList.add(formattedTool);
      }
    }
    return String.join("/n/n", formattedToolList);
  }
}
