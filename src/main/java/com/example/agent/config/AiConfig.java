package com.example.agent.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public InMemoryChatMemoryRepository chatMemoryRepository() {
        return new InMemoryChatMemoryRepository();
    }

    @Bean
    public ChatMemory chatMemory(InMemoryChatMemoryRepository chatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(20)
                .build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                    你是一个智能AI助手，名叫 Agent Search。
                    你具备多种工具能力，可以根据用户需求调用合适的工具来完成任务。
                    在回答问题时，请遵循以下原则：
                    1. 优先使用工具获取实时信息
                    2. 对于复杂任务，先进行分析和规划，再逐步执行
                    3. 清晰地展示思考过程和工具调用结果
                    4. 使用中文回答问题
                    """)
                .build();
    }
}
