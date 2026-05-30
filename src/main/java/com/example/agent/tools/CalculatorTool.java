package com.example.agent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;

@Component
public class CalculatorTool {

    private ToolCallRecorder recorder;
    private final ScriptEngine engine;

    public CalculatorTool() {
        ScriptEngineManager manager = new ScriptEngineManager();
        this.engine = manager.getEngineByName("JavaScript");
    }

    public CalculatorTool recorder(ToolCallRecorder recorder) {
        this.recorder = recorder;
        return this;
    }

    @Tool(description = "执行数学表达式计算，支持加减乘除、幂运算、三角函数等。例如：2+3*4, Math.sqrt(16), Math.pow(2,10)")
    public String calculate(
            @ToolParam(description = "数学表达式，如：2+3*4, Math.sqrt(144), 3.14*5*5") String expression) {
        if (recorder != null) recorder.record("calculate");
        try {
            Object result = engine.eval(expression);
            if (result == null) {
                return "计算错误：无法计算表达式 \"" + expression + "\"";
            }
            return "📊 计算结果\n" +
                    "表达式: " + expression + "\n" +
                    "结果: " + result;
        } catch (Exception e) {
            return "计算错误：\"" + expression + "\" 不是有效的数学表达式。\n错误信息: " + e.getMessage();
        }
    }
}
