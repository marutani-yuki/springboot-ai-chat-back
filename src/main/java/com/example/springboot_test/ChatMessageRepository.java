package com.example.springboot_test;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage>  findByUserIdByOrderByCreatedAtAscIdAsc(Long userId);
    void deleteByUserId(Long userId);
}
