package com.chatwithdocument.backend.service.impl;

import com.chatwithdocument.backend.dto.request.ChatRequest;
import com.chatwithdocument.backend.dto.response.ChatMessageResponse;
import com.chatwithdocument.backend.dto.response.ChatResponse;
import com.chatwithdocument.backend.entity.*;
import com.chatwithdocument.backend.exception.*;
import com.chatwithdocument.backend.repository.*;
import com.chatwithdocument.backend.service.AiServiceClient;
import com.chatwithdocument.backend.service.ChatService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements ChatService {

    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;
    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;
    private final AiServiceClient aiServiceClient;

    private static final String SENDER_USER = "USER";
    private static final String SENDER_AI = "AI";
    private static final String STATUS_READY = "READY";

    /**
     * Ask question using RAG AI service
     */
    @Override
    @Transactional
    public ChatResponse askQuestion(ChatRequest request,
                                    String userEmail) {

        log.info("Chat request received | user={} | documentId={}",
                userEmail,
                request.getDocumentId());

        User user = getUser(userEmail);
        Document document = getDocument(request.getDocumentId());

        validateOwnership(document, user);
        validateDocumentReady(document);

        ChatSession session = getOrCreateSession(user, document);

        // Save user message
        saveMessage(session, SENDER_USER, request.getQuestion());

        log.info("Calling AI service for documentId={}", document.getId());

        ChatResponse aiResponse =
                aiServiceClient.askQuestion(
                        document.getId(),
                        request.getQuestion()
                );

        // Save AI message
        saveMessage(session, SENDER_AI, aiResponse.getAnswer());

        log.info("AI response stored for session {}", session.getId());

        return aiResponse;
    }

    /**
     * Get chat history with pagination
     */
    @SuppressWarnings("null")
@Override
    public Page<ChatMessageResponse> getChatHistory(
            Long sessionId,
            String userEmail,
            int page,
            int size) {

        User user = getUser(userEmail);

        ChatSession session = sessionRepository
                .findById(sessionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Session not found"));

        validateOwnership(session.getDocument(), user);

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by("createdAt").ascending()
                );

        return messageRepository
                .findBySession(session, pageable)
                .map(msg -> new ChatMessageResponse(
                        msg.getSender(),
                        msg.getContent(),
                        msg.getCreatedAt()
                ));
    }

    // ---------------------------------------
    // Helper Methods
    // ---------------------------------------

    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BadRequestException("User not found"));
    }

    @SuppressWarnings("null")
private Document getDocument(Long documentId) {

        return documentRepository.findById(documentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Document not found"));
    }

    private void validateOwnership(Document document, User user) {

        if (!document.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("Access denied");
        }
    }

    private void validateDocumentReady(Document document) {

        if (!STATUS_READY.equals(document.getStatus())) {
            throw new BadRequestException("Document is not ready yet");
        }
    }

    private ChatSession getOrCreateSession(User user, Document document) {

        return sessionRepository
                .findByUserAndDocument(user, document)
                .orElseGet(() -> {

                    ChatSession newSession = new ChatSession();
                    newSession.setUser(user);
                    newSession.setDocument(document);

                    ChatSession saved =
                            sessionRepository.save(newSession);

                    log.info("Created new chat session {}", saved.getId());

                    return saved;
                });
    }

    private void saveMessage(ChatSession session,
                             String sender,
                             String content) {

        ChatMessage message = new ChatMessage();
        message.setSender(sender);
        message.setContent(content);
        message.setSession(session);

        messageRepository.save(message);
    }
}