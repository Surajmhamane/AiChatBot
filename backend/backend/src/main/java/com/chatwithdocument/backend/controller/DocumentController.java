package com.chatwithdocument.backend.controller;

import com.chatwithdocument.backend.dto.response.DocumentResponse;
import com.chatwithdocument.backend.dto.response.DocumentUploadResponse;
import com.chatwithdocument.backend.service.DocumentService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping("/upload")
    public ResponseEntity<DocumentUploadResponse> upload(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                documentService.uploadDocument(file, email)
        );
    }
    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getDocument(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                documentService.getDocument(
                        id,
                        authentication.getName()
                )
        );
    }
    @GetMapping
    public ResponseEntity<Page<DocumentResponse>> getUserDocuments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        return ResponseEntity.ok(
                documentService.getUserDocuments(
                        authentication.getName(),
                        page,
                        size
                )
        );
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable Long id,
            Authentication authentication) {

        documentService.deleteDocument(
                id,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}