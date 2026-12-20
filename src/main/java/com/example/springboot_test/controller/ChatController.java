package com.example.springboot_test.controller;

import com.example.springboot_test.dto.ChatMessageResponse;
import com.example.springboot_test.dto.ChatMessageSendRequest;
import com.example.springboot_test.entity.ChatMessage;
import com.example.springboot_test.repository.ChatMessageRepository;
import com.example.springboot_test.service.ChatMessageService;

import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/messages")
public class ChatController {

    private final ChatMessageService chatMessageService;

    public ChatController(ChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    // メッセージ受け取り時
    @PostMapping
    public List<ChatMessageResponse> chat(@RequestBody ChatMessageSendRequest request) {
        return chatMessageService.reply(request);

    }

    // チャット全取得
    @GetMapping
    public List<ChatMessageResponse> getAllCurrentuserMEssages() {
        return chatMessageService.getAllCurrentUserMessages();

    }

    // チャット全消去
    @DeleteMapping
    public void deleteAllCurrentUserMessages() {
        chatMessageService.deleteAllCurrentUserMessages();
    }
}
