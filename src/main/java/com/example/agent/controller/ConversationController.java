package com.example.agent.controller;

import com.example.agent.agent.AgentService;
import com.example.agent.model.Conversation;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final AgentService agentService;

    public ConversationController(AgentService agentService) {
        this.agentService = agentService;
    }

    /**
     * 获取所有会话列表
     */
    @GetMapping
    public List<Conversation> listConversations() {
        Map<String, String> conversations = agentService.getAllConversations();
        List<Conversation> result = new ArrayList<>();
        conversations.forEach((id, title) ->
                result.add(new Conversation(id, title, LocalDateTime.now(), LocalDateTime.now()))
        );
        return result;
    }

    /**
     * 获取指定会话的历史消息
     */
    @GetMapping("/{conversationId}/messages")
    public List<Map<String, String>> getMessages(@PathVariable String conversationId) {
        return agentService.getConversationHistory(conversationId).stream()
                .map(msg -> Map.of(
                        "role", msg.getMessageType().getValue(),
                        "content", msg.getText()
                ))
                .toList();
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/{conversationId}")
    public Map<String, String> deleteConversation(@PathVariable String conversationId) {
        agentService.deleteConversation(conversationId);
        return Map.of("status", "deleted", "conversationId", conversationId);
    }
}
