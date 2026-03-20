package com.chatwithdocument.backend.service.impl;

import com.chatwithdocument.backend.dto.response.DocumentResponse;
import com.chatwithdocument.backend.dto.response.DocumentUploadResponse;
import com.chatwithdocument.backend.entity.Document;
import com.chatwithdocument.backend.entity.User;
import com.chatwithdocument.backend.exception.BadRequestException;
import com.chatwithdocument.backend.exception.ResourceNotFoundException;
import com.chatwithdocument.backend.exception.UnauthorizedException;
import com.chatwithdocument.backend.repository.DocumentRepository;
import com.chatwithdocument.backend.repository.UserRepository;
import com.chatwithdocument.backend.service.AiServiceClient;
import com.chatwithdocument.backend.service.DocumentService;
import com.chatwithdocument.backend.util.FileStorageUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;
    private final FileStorageUtil fileStorageUtil;
    private final AiServiceClient aiServiceClient;
    private static final Logger log =
        LoggerFactory.getLogger(DocumentServiceImpl.class);

    @Override
    public DocumentUploadResponse uploadDocument(
            MultipartFile file,
            String userEmail) {
        log.info("User {} uploading file: {}",userEmail,file.getOriginalFilename());

        if (!"application/pdf".equals(file.getContentType())) {
            throw new BadRequestException("Only PDF files are allowed");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new BadRequestException("User not found"));

        String filePath =
                fileStorageUtil.saveFile(file, user.getId());

        Document document = new Document();
        document.setFilename(file.getOriginalFilename());
        document.setStoragePath(filePath);
        document.setStatus("UPLOADED");
        document.setUser(user);

        documentRepository.save(document);

        documentRepository.save(document);
        log.info("Document {} saved with status UPLOADED",
        document.getId());

        aiServiceClient.processDocument(
                document.getId(),
                filePath
        );

        return new DocumentUploadResponse(
                document.getId(),
                document.getStatus()
        );
    }

        @Override
        public DocumentResponse getDocument(Long id, String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new BadRequestException("User not found"));

        @SuppressWarnings("null")
        Document document = documentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Document not found"));

        if (!document.getUser().getId().equals(user.getId())) {
                throw new UnauthorizedException("Access denied");
        }

        return new DocumentResponse(
                document.getId(),
                document.getFilename(),
                document.getStatus(),
                document.getCreatedAt()
        );
        }

        @Override
        public Page<DocumentResponse> getUserDocuments(
                String userEmail,
                int page,
                int size) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new BadRequestException("User not found"));

        PageRequest pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by("createdAt").descending()
                );

        return documentRepository.findByUser(user, pageable)
                .map(doc -> new DocumentResponse(
                        doc.getId(),
                        doc.getFilename(),
                        doc.getStatus(),
                        doc.getCreatedAt()
                ));
        }
        @SuppressWarnings("null")
        @Override
        @Transactional
        public void deleteDocument(Long id, String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new BadRequestException("User not found"));

        Document document = documentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Document not found"));

        if (!document.getUser().getId().equals(user.getId())) {
                throw new UnauthorizedException("Access denied");
        }

        log.info("Deleting document {} for user {}",
                id, userEmail);

        // 1️⃣ Delete file first
        fileStorageUtil.deleteFile(document.getStoragePath());

        // 2️⃣ Delete DB record
        documentRepository.delete(document);

        log.info("Document {} deleted successfully", id);
        }
}