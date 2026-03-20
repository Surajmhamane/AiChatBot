package com.chatwithdocument.backend.controller;

import com.chatwithdocument.backend.dto.request.ChatRequest;
import com.chatwithdocument.backend.dto.response.ChatMessageResponse;
import com.chatwithdocument.backend.dto.response.ChatResponse;
import com.chatwithdocument.backend.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/ask")
    public ResponseEntity<ChatResponse> askQuestion(
            @Valid @RequestBody ChatRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                chatService.askQuestion(
                        request,
                        authentication.getName()
                )
        );
    }
    @GetMapping("/history/{sessionId}")
public ResponseEntity<Page<ChatMessageResponse>> getHistory(
        @PathVariable Long sessionId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        Authentication authentication) {

    return ResponseEntity.ok(
            chatService.getChatHistory(
                    sessionId,
                    authentication.getName(),
                    page,
                    size
            )
    );
}
}