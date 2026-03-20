package com.chatwithdocument.backend.service;

import org.springframework.data.domain.Page;

import com.chatwithdocument.backend.dto.request.ChatRequest;
import com.chatwithdocument.backend.dto.response.ChatMessageResponse;
import com.chatwithdocument.backend.dto.response.ChatResponse;

public interface ChatService {

    ChatResponse askQuestion(ChatRequest request,
                             String userEmail);
    Page<ChatMessageResponse> getChatHistory(
        Long sessionId,
        String userEmail,
        int page,
        int size
);
                            
    
}