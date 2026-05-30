package com.example.agent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class WebSearchTool {

    private ToolCallRecorder recorder;

    public WebSearchTool recorder(ToolCallRecorder recorder) {
        this.recorder = recorder;
        return this;
    }

    @Tool(description = "搜索互联网获取信息，返回相关的搜索结果列表")
    public String searchWeb(
            @ToolParam(description = "搜索关键词") String query,
            @ToolParam(description = "返回结果数量，默认5") Integer count) {
        if (recorder != null) recorder.record("searchWeb");
        if (count == null) {
            count = 5;
        }

        // 模拟搜索结果
        List<Map<String, String>> results = List.of(
                Map.of("title", "Spring AI 官方文档", "url", "https://docs.spring.io/spring-ai",
                        "snippet", "Spring AI 是 Spring 生态的 AI 应用开发框架，提供统一的 API 抽象..."),
                Map.of("title", "Spring AI Alibaba 开源项目", "url", "https://github.com/alibaba/spring-ai-alibaba",
                        "snippet", "Spring AI Alibaba 提供阿里云通义系列模型的原生适配..."),
                Map.of("title", "DashScope API 文档", "url", "https://help.aliyun.com/dashscope",
                        "snippet", "DashScope 是阿里云提供的大模型服务平台，支持 qwen-max 等模型..."),
                Map.of("title", "Qwen 大模型技术博客", "url", "https://qwenlm.github.io",
                        "snippet", "通义千问是阿里云开源的大语言模型系列，支持多模态和工具调用..."),
                Map.of("title", "AI Agent 开发最佳实践", "url", "https://example.com/ai-agent-best-practices",
                        "snippet", "构建 AI Agent 的核心模式包括 ReAct、Plan-and-Execute 等...")
        );

        StringBuilder sb = new StringBuilder();
        sb.append("搜索关键词: ").append(query).append("\n");
        sb.append("找到 ").append(Math.min(count, results.size())).append(" 条结果:\n\n");

        for (int i = 0; i < Math.min(count, results.size()); i++) {
            Map<String, String> result = results.get(i);
            sb.append(i + 1).append(". ").append(result.get("title")).append("\n");
            sb.append("   链接: ").append(result.get("url")).append("\n");
            sb.append("   摘要: ").append(result.get("snippet")).append("\n\n");
        }

        return sb.toString();
    }
}
