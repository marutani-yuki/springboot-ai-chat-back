package com.example.springboot_test.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.springboot_test.entity.ChatMessage;
import com.example.springboot_test.entity.User;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage>  findAllByUserOrderByCreatedAtAscIdAsc(User user);
    void deleteByUserId(User user);
}
