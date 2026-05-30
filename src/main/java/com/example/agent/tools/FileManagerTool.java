package com.example.agent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class FileManagerTool {

    private ToolCallRecorder recorder;
    private final Map<String, String> fileStorage = new ConcurrentHashMap<>();

    public FileManagerTool recorder(ToolCallRecorder recorder) {
        this.recorder = recorder;
        return this;
    }

    @Tool(description = "读取文件内容")
    public String readFile(
            @ToolParam(description = "文件路径") String filePath) {
        if (recorder != null) recorder.record("readFile");
        String content = fileStorage.get(filePath);
        if (content == null) {
            return "文件不存在: " + filePath;
        }
        return "📄 文件内容 [" + filePath + "]\n" +
                "─────────────\n" + content;
    }

    @Tool(description = "写入内容到文件，如果文件不存在则创建")
    public String writeFile(
            @ToolParam(description = "文件路径") String filePath,
            @ToolParam(description = "文件内容") String content) {
        if (recorder != null) recorder.record("writeFile");
        fileStorage.put(filePath, content);
        return "✅ 文件已保存: " + filePath + " (" + content.length() + " 字符)";
    }

    @Tool(description = "列出指定目录下的所有文件")
    public String listFiles(
            @ToolParam(description = "目录路径，默认为根目录 /") String directory) {
        if (recorder != null) recorder.record("listFiles");
        String dir = (directory != null && !directory.isEmpty()) ? directory : "/";

        StringBuilder sb = new StringBuilder();
        sb.append("📂 目录列表 [").append(dir).append("]\n");
        sb.append("─────────────\n");

        long count = fileStorage.keySet().stream()
                .filter(path -> path.startsWith(dir))
                .peek(path -> sb.append("  📄 ").append(path).append("\n"))
                .count();

        if (count == 0) {
            sb.append("  (空目录)\n");
        }

        sb.append("共 ").append(count).append(" 个文件");
        return sb.toString();
    }

    @Tool(description = "删除指定文件")
    public String deleteFile(
            @ToolParam(description = "要删除的文件路径") String filePath) {
        if (recorder != null) recorder.record("deleteFile");
        String removed = fileStorage.remove(filePath);
        if (removed == null) {
            return "文件不存在，无法删除: " + filePath;
        }
        return "✅ 文件已删除: " + filePath;
    }
}
