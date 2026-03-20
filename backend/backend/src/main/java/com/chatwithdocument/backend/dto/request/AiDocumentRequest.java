package com.chatwithdocument.backend.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AiDocumentRequest {

    private Long documentId;
    private String filePath;
}