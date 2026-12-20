package com.example.springboot_test.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.springboot_test.entity.ChatMessage;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage>  findByUserIdByOrderByCreatedAtAscIdAsc(Long userId);
    void deleteByUserId(Long userId);
}
