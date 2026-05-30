package com.example.agent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class WeatherTool {

    private ToolCallRecorder recorder;

    public WeatherTool recorder(ToolCallRecorder recorder) {
        this.recorder = recorder;
        return this;
    }

    @Tool(description = "查询指定城市的天气信息，包括温度、湿度、天气状况等")
    public String getWeather(
            @ToolParam(description = "城市名称，如：北京、上海、深圳") String city,
            @ToolParam(description = "日期，格式：yyyy-MM-dd，默认今天") String date) {

        if (recorder != null) recorder.record("getWeather");

        // 模拟天气数据
        Map<String, Map<String, Object>> weatherData = Map.of(
                "北京", Map.of("temperature", 28, "humidity", 45, "condition", "晴", "wind", "北风3级", "aqi", 65),
                "上海", Map.of("temperature", 32, "humidity", 78, "condition", "多云", "wind", "东南风2级", "aqi", 52),
                "深圳", Map.of("temperature", 35, "humidity", 85, "condition", "雷阵雨", "wind", "南风4级", "aqi", 38),
                "杭州", Map.of("temperature", 30, "humidity", 72, "condition", "阴", "wind", "东风2级", "aqi", 48),
                "成都", Map.of("temperature", 26, "humidity", 68, "condition", "小雨", "wind", "微风", "aqi", 55)
        );

        String targetCity = city;
        Map<String, Object> data = weatherData.get(targetCity);
        if (data == null) {
            data = Map.of("temperature", 25, "humidity", 60, "condition", "晴", "wind", "微风", "aqi", 50);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("📍 ").append(targetCity).append(" 天气预报\n");
        if (date != null && !date.isEmpty()) {
            sb.append("📅 日期: ").append(date).append("\n");
        }
        sb.append("─────────────\n");
        sb.append("🌡 温度: ").append(data.get("temperature")).append("°C\n");
        sb.append("💧 湿度: ").append(data.get("humidity")).append("%\n");
        sb.append("🌤 天气: ").append(data.get("condition")).append("\n");
        sb.append("💨 风力: ").append(data.get("wind")).append("\n");
        sb.append("🫁 空气质量: AQI ").append(data.get("aqi")).append("\n");

        return sb.toString();
    }

    @Tool(description = "获取指定城市未来3天的天气预报")
    public String getForecast(
            @ToolParam(description = "城市名称") String city) {

        if (recorder != null) recorder.record("getForecast");

        StringBuilder sb = new StringBuilder();
        sb.append("📍 ").append(city).append(" 未来3天天气预报\n");
        sb.append("─────────────────────\n");
        sb.append("📅 明天: 晴转多云, 22~30°C\n");
        sb.append("📅 后天: 多云, 20~28°C\n");
        sb.append("📅 大后天: 小雨转阴, 18~25°C\n");

        return sb.toString();
    }
}
