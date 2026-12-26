package com.example.springboot_test.service;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.springboot_test.dto.ChatMessageResponse;
import com.example.springboot_test.dto.ChatMessageSendRequest;
import com.example.springboot_test.dto.GuestMessageResponse;
import com.example.springboot_test.entity.ChatMessage;
import com.example.springboot_test.entity.User;
import com.example.springboot_test.repository.ChatMessageRepository;
import com.example.springboot_test.repository.UserRepository;
import com.example.springboot_test.security.AuthUserPrincipal;

@Service
@Transactional
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;
    private final ChatClient chatClient;
    private final UserRepository userRepository;



    public ChatMessageService(ChatMessageRepository chatMessageRepository, ChatClient.Builder builder, UserRepository userRepository) {
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
        this.chatClient = builder
            .defaultSystem("あなたは簡潔な日本語のAIアシスタントです")
            .build();
    }


    public List<ChatMessageResponse> reply(ChatMessageSendRequest request) {
              Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthUserPrincipal principal)){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "未認証です");
        }
        
        User user = userRepository.findById(principal.id()).orElseThrow();

               //エンティティーに変換してDBに保存
        ChatMessage userMessage = ChatMessage.of(user, "user",request.content());
        ChatMessage savedUserMessage = chatMessageRepository.save(userMessage);

        //AIの返信もエンティティー化してDBに保存
        String aiReply = chatClient.prompt().user(request.content()).call().content();
        ChatMessage assistantMessage = ChatMessage.of(user,"assistant", aiReply);
        ChatMessage savedAssistantMessage = chatMessageRepository.save(assistantMessage);

        return List.of(
            ChatMessageResponse.from(savedUserMessage),
            ChatMessageResponse.from(savedAssistantMessage)
        );
    }


    public List<ChatMessageResponse> getAllCurrentUserMessages() {
         Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthUserPrincipal principal)){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "未認証です");
        }
        User currentUser = userRepository.findById(principal.id()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"ユーザーが見つかりません"));
        return chatMessageRepository.findAllByUserOrderByCreatedAtAscIdAsc(currentUser).stream().map(ChatMessageResponse::from).toList();
         
    }


    public void deleteAllCurrentUserMessages(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthUserPrincipal principal)){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "未認証です");
        }
        chatMessageRepository.deleteAllByIdInBatch(List.of(principal.id()));
    }


    public GuestMessageResponse replyGuestMessage(ChatMessageSendRequest request) {
        String aiReply = chatClient.prompt().user(request.content()).call().content();
        return new GuestMessageResponse("assistant", aiReply);
    }




}
