package com.chatwithdocument.backend.service;

import com.chatwithdocument.backend.dto.response.DocumentResponse;
import com.chatwithdocument.backend.dto.response.DocumentUploadResponse;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;


public interface DocumentService {

    DocumentUploadResponse uploadDocument(
            MultipartFile file,
            String userEmail
    );
    DocumentResponse getDocument(Long id, String userEmail);

Page<DocumentResponse> getUserDocuments(
        String userEmail,
        int page,
        int size
);

void deleteDocument(Long id, String userEmail);
}