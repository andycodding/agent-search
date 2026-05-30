package com.example.agent.model;

import java.time.LocalDateTime;

public record Conversation(
        String id,
        String title,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static Conversation create(String id, String title) {
        LocalDateTime now = LocalDateTime.now();
        return new Conversation(id, title, now, now);
    }
}
