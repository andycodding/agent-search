package com.example.agent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Component
public class DateTimeTool {

    private ToolCallRecorder recorder;

    public DateTimeTool recorder(ToolCallRecorder recorder) {
        this.recorder = recorder;
        return this;
    }

    @Tool(description = "获取当前日期和时间信息")
    public String getCurrentDateTime(
            @ToolParam(description = "时区ID，如：Asia/Shanghai, America/New_York, Europe/London。默认为 Asia/Shanghai") String timezone,
            @ToolParam(description = "日期格式，如：yyyy-MM-dd HH:mm:ss。默认为 yyyy-MM-dd HH:mm:ss") String format) {
        if (recorder != null) recorder.record("getCurrentDateTime");
        try {
            ZoneId zoneId = (timezone != null && !timezone.isEmpty())
                    ? ZoneId.of(timezone)
                    : ZoneId.of("Asia/Shanghai");

            String pattern = (format != null && !format.isEmpty())
                    ? format
                    : "yyyy-MM-dd HH:mm:ss";

            LocalDateTime now = LocalDateTime.now(zoneId);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

            return "🕐 当前时间信息\n" +
                    "时区: " + zoneId + "\n" +
                    "时间: " + now.format(formatter) + "\n" +
                    "星期: " + getDayOfWeek(now) + "\n" +
                    "今年第: " + now.getDayOfYear() + " 天";
        } catch (Exception e) {
            return "获取时间错误: " + e.getMessage();
        }
    }

    @Tool(description = "计算两个日期之间的天数差")
    public String daysBetween(
            @ToolParam(description = "开始日期，格式：yyyy-MM-dd") String startDate,
            @ToolParam(description = "结束日期，格式：yyyy-MM-dd") String endDate) {
        if (recorder != null) recorder.record("daysBetween");
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            long days = java.time.temporal.ChronoUnit.DAYS.between(start, end);

            return "📅 日期计算\n" +
                    "从 " + startDate + " 到 " + endDate + "\n" +
                    "相差 " + Math.abs(days) + " 天" +
                    (days > 0 ? "（结束日期在开始日期之后）" : "（结束日期在开始日期之前）");
        } catch (Exception e) {
            return "日期计算错误: " + e.getMessage();
        }
    }

    private String getDayOfWeek(LocalDateTime dateTime) {
        String[] days = {"星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日"};
        return days[dateTime.getDayOfWeek().getValue() - 1];
    }
}
