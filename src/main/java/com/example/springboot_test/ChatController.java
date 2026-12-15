package com.example.springboot_test;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder builder) {
        this.chatClient = builder
            .defaultSystem("あなたは簡潔な日本語のAIアシスタントです")
            .build();
    }

    @PostMapping("/api/hello")
    public String chat(@RequestBody String message) {
        return chatClient.prompt()
        .user(message)
        .call()
        .content();
    }

}
