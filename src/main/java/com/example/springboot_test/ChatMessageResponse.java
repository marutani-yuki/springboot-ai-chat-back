package com.example.springboot_test;

import java.time.Instant;

public record ChatMessageResponse(
Long id,
User user,
String role,
String content,
Instant createdAt
) {

    public static ChatMessageResponse from(ChatMessage message) {
        return new ChatMessageResponse(
            message.getId(),
            message.getUser(),
            message.getRole(),
            message.getContent(),
            message.getCreatedAt()
        );
    }
}
