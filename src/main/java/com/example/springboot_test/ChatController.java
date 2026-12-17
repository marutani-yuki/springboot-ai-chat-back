package com.example.springboot_test;

import com.example.springboot_test.ChatMessageRepository;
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

    private final ChatClient chatClient;
    private final ChatMessageRepository repository;


    public ChatController(ChatClient.Builder builder, ChatMessageRepository repository) {

        this.chatClient = builder
            .defaultSystem("あなたは簡潔な日本語のAIアシスタントです")
            .build();

        this.repository = repository;
    }

    //メッセージ受け取り時
    @PostMapping
    public List<ChatMessageResponse> chat(@RequestBody ChatMessageSendRequest request) {

        //エンティティーに変換してDBに保存
        ChatMessage userMessage = ChatMessage.of("user", request.content());
        ChatMessage savedUserMessage = repository.save(userMessage);

        //AIの返信もエンティティー化してDBに保存
        String aiReply = chatClient.prompt().user(request.content()).call().content();
        ChatMessage assistantMessage = ChatMessage.of("assistant", aiReply);
        ChatMessage savedAssistantMessage = repository.save(assistantMessage);

        return List.of(
            ChatMessageResponse.from(savedUserMessage),
            ChatMessageResponse.from(savedAssistantMessage)
        );
    }

    //チャット全取得
    @GetMapping
    public List<ChatMessageResponse> list() {
        return repository.findAllByOrderByCreatedAtAscIdAsc().stream().map(ChatMessageResponse::from).toList();

    }

    //チャット全消去
    @DeleteMapping
    public void deleteAll() {
        repository.deleteAllInBatch();
    }
}
