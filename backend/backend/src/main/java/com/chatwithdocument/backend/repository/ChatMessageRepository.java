package com.chatwithdocument.backend.repository;

import com.chatwithdocument.backend.entity.ChatMessage;
import com.chatwithdocument.backend.entity.ChatSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    Page<ChatMessage> findBySession(ChatSession session, Pageable pageable);
}

