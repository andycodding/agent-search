package com.example.agent.tools;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 工具调用记录器，用于追踪一次对话请求中调用了哪些工具。
 * 每次请求创建一个新实例，传递给各工具对象，在工具方法执行时记录调用。
 */
public class ToolCallRecorder {

    private static final Map<String, String> FRIENDLY_NAMES = Map.of(
            "searchWeb", "网络搜索",
            "getWeather", "天气查询",
            "getForecast", "天气预报",
            "calculate", "计算器",
            "getCurrentDateTime", "日期时间",
            "daysBetween", "日期计算",
            "readFile", "文件读取",
            "writeFile", "文件写入",
            "listFiles", "文件列表",
            "deleteFile", "文件删除"
    );

    private final Set<String> usedTools = Collections.synchronizedSet(new LinkedHashSet<>());

    /**
     * 记录工具调用
     */
    public void record(String toolMethodName) {
        usedTools.add(toolMethodName);
    }

    /**
     * 是否有工具被调用
     */
    public boolean hasTools() {
        return !usedTools.isEmpty();
    }

    /**
     * 格式化已使用的工具名称列表，返回中文名称用顿号分隔
     * 例如："网络搜索、天气查询"
     */
    public String formatToolNames() {
        return usedTools.stream()
                .map(name -> FRIENDLY_NAMES.getOrDefault(name, name))
                .collect(Collectors.joining("、"));
    }
}
