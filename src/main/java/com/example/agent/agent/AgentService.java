package com.example.agent.agent;

import com.example.agent.tools.CalculatorTool;
import com.example.agent.tools.DateTimeTool;
import com.example.agent.tools.FileManagerTool;
import com.example.agent.tools.ToolCallRecorder;
import com.example.agent.tools.WeatherTool;
import com.example.agent.tools.WebSearchTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AgentService {

    private static final Logger log = LoggerFactory.getLogger(AgentService.class);

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;
    private final Map<String, String> conversationTitles = new ConcurrentHashMap<>();

    public AgentService(ChatClient chatClient, ChatMemory chatMemory) {
        this.chatClient = chatClient;
        this.chatMemory = chatMemory;
    }

    /**
     * 同步聊天
     */
    public String chat(String message, String conversationId) {
        log.info("Chat request [{}]: {}", conversationId, message);

        ToolCallRecorder recorder = new ToolCallRecorder();

        String response = chatClient.prompt()
                .user(message)
                .advisors(a -> a
                        .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                        .param(ChatMemory.CONVERSATION_ID, conversationId)
                )
                .tools(new WebSearchTool().recorder(recorder),
                        new WeatherTool().recorder(recorder),
                        new CalculatorTool().recorder(recorder),
                        new DateTimeTool().recorder(recorder),
                        new FileManagerTool().recorder(recorder))
                .call()
                .content();

        conversationTitles.putIfAbsent(conversationId,
                message.length() > 20 ? message.substring(0, 20) + "..." : message);

        if (recorder.hasTools()) {
            response = response + "\n\n【使用" + recorder.formatToolNames() + "】";
        }

        return response;
    }

    /**
     * 流式聊天
     */
    public Flux<String> chatStream(String message, String conversationId) {
        log.info("Stream chat request [{}]: {}", conversationId, message);

        conversationTitles.putIfAbsent(conversationId,
                message.length() > 20 ? message.substring(0, 20) + "..." : message);

        ToolCallRecorder recorder = new ToolCallRecorder();

        return chatClient.prompt()
                .user(message)
                .advisors(a -> a
                        .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                        .param(ChatMemory.CONVERSATION_ID, conversationId)
                )
                .tools(new WebSearchTool().recorder(recorder),
                        new WeatherTool().recorder(recorder),
                        new CalculatorTool().recorder(recorder),
                        new DateTimeTool().recorder(recorder),
                        new FileManagerTool().recorder(recorder))
                .stream()
                .content()
                .concatWith(Flux.defer(() -> {
                    if (recorder.hasTools()) {
                        return Flux.just("\n\n【使用" + recorder.formatToolNames() + "】");
                    }
                    return Flux.empty();
                }));
    }

    /**
     * 获取会话历史消息
     */
    public List<Message> getConversationHistory(String conversationId) {
        return chatMemory.get(conversationId);
    }

    /**
     * 删除会话
     */
    public void deleteConversation(String conversationId) {
        chatMemory.clear(conversationId);
        conversationTitles.remove(conversationId);
    }

    /**
     * 获取所有会话信息
     */
    public Map<String, String> getAllConversations() {
        return Collections.unmodifiableMap(conversationTitles);
    }
}
