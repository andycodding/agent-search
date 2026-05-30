package com.example.agent.model;

import java.util.List;

public record ChatRequest(
        String message,
        String conversationId
) {
    public ChatRequest {
        if (conversationId == null || conversationId.isBlank()) {
            conversationId = java.util.UUID.randomUUID().toString();
        }
    }
}
