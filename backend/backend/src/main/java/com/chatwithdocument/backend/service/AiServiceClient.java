package com.chatwithdocument.backend.service;

import com.chatwithdocument.backend.dto.response.ChatResponse;

public interface AiServiceClient {

    void processDocument(Long documentId, String filePath);
    ChatResponse askQuestion(Long documentId, String question);
}