package com.chatwithdocument.backend.repository;

import com.chatwithdocument.backend.entity.ChatSession;
import com.chatwithdocument.backend.entity.Document;
import com.chatwithdocument.backend.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {

    Optional<ChatSession> 
findByUserAndDocument(User user, Document document);
}