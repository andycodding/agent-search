package com.example.agent.controller;

import com.example.agent.agent.AgentService;
import com.example.agent.model.ChatRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final AgentService agentService;

    public ChatController(AgentService agentService) {
        this.agentService = agentService;
    }

    /**
     * 同步聊天接口
     */
    @PostMapping
    public Map<String, String> chat(@RequestBody ChatRequest request) {
        String response = agentService.chat(request.message(), request.conversationId());
        return Map.of(
                "content", response,
                "conversationId", request.conversationId()
        );
    }

    /**
     * 流式聊天接口 (SSE) — GET
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(
            @RequestParam String message,
            @RequestParam(required = false) String conversationId,
            HttpServletResponse response) {
        if (conversationId == null || conversationId.isBlank()) {
            conversationId = UUID.randomUUID().toString();
        }
        configureSseResponse(response);
        return wrapAsSse(agentService.chatStream(message, conversationId));
    }

    /**
     * 流式聊天接口 (SSE) — POST
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStreamPost(@RequestBody ChatRequest request,
                                       HttpServletResponse response) {
        configureSseResponse(response);
        return wrapAsSse(agentService.chatStream(request.message(), request.conversationId()));
    }

    /**
     * 将原始 token 流包装为标准 SSE 格式。
     * 注意：Spring WebFlux 在 TEXT_EVENT_STREAM 模式下会自动将每个 Flux 元素
     * 包装为 "data:{元素}\n\n"，因此这里不需要再手动添加 "data:" 前缀。
     * 只需要在流结束时追加 [DONE] 信号。
     */
    private Flux<String> wrapAsSse(Flux<String> tokenStream) {
        return tokenStream.concatWith(Flux.just("[DONE]"));
    }

    /**
     * 设置响应头，防止反向代理缓冲 SSE 流。
     */
    private void configureSseResponse(HttpServletResponse response) {
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Cache-Control", "no-cache");
    }
}
