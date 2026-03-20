package com.chatwithdocument.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ChatMessageResponse {

    private String sender;
    private String message;
    private LocalDateTime createdAt;
}