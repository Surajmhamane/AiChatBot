package com.chatwithdocument.backend.service.impl;

import com.chatwithdocument.backend.dto.request.AiDocumentRequest;
import com.chatwithdocument.backend.dto.request.ChatRequest;
import com.chatwithdocument.backend.dto.response.AiDocumentResponse;
import com.chatwithdocument.backend.dto.response.ChatResponse;
import com.chatwithdocument.backend.entity.Document;
import com.chatwithdocument.backend.repository.DocumentRepository;
import com.chatwithdocument.backend.service.AiServiceClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiServiceClientImpl implements AiServiceClient {

    private final DocumentRepository documentRepository;
    private final WebClient webClient;

    /**
     * Send document to AI service for vector ingestion
     */
    @Async("documentExecutor")
    @Override
    @CircuitBreaker(name = "aiService", fallbackMethod = "fallbackProcess")
    @Retry(name = "aiService")
    public void processDocument(Long documentId, String filePath) {

        log.info("Starting AI processing for documentId={}", documentId);

        @SuppressWarnings("null")
        Document document = documentRepository
                .findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        try {

            document.setStatus("PROCESSING");
            documentRepository.save(document);

            AiDocumentRequest request =
                    new AiDocumentRequest(documentId, filePath);

            AiDocumentResponse response =
                    webClient.post()
                            .uri("/ingest")
                            .bodyValue(request)
                            .retrieve()
                            .bodyToMono(AiDocumentResponse.class)
                            .timeout(Duration.ofSeconds(60))
                            .block();

            if (response != null &&
                    "SUCCESS".equalsIgnoreCase(response.getStatus())) {

                document.setStatus("READY");
                log.info("Document {} successfully ingested by AI service", documentId);

            } else {

                document.setStatus("FAILED");
                log.warn("AI service returned unsuccessful response for document {}", documentId);
            }

        } catch (WebClientResponseException ex) {

            log.error("AI service HTTP error for document {}", documentId, ex);
            document.setStatus("FAILED");

        } catch (Exception ex) {

            log.error("Unexpected error while processing document {}", documentId, ex);
            document.setStatus("FAILED");
        }

        documentRepository.save(document);
    }

    /**
     * Fallback for document ingestion
     */
    public void fallbackProcess(Long documentId,
                                String filePath,
                                Throwable throwable) {

        log.error("Fallback triggered for AI document processing. documentId={}", documentId, throwable);

        @SuppressWarnings("null")
        Document document = documentRepository
                .findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        document.setStatus("FAILED");
        documentRepository.save(document);
    }

    /**
     * Ask question to AI service
     */
    @Override
    @CircuitBreaker(name = "aiService", fallbackMethod = "fallbackAsk")
    @Retry(name = "aiService")
    public ChatResponse askQuestion(Long documentId, String question) {

        log.info("Sending question to AI service | documentId={} | question={}", documentId, question);

        try {

            return webClient.post()
                    .uri("/chat")
                    .bodyValue(new ChatRequest(documentId, question))
                    .retrieve()
                    .bodyToMono(ChatResponse.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();

        } catch (Exception ex) {

            log.error("Error calling AI service for question", ex);
            throw ex;
        }
    }

    /**
     * Fallback for chat
     */
    public ChatResponse fallbackAsk(Long documentId,
                                    String question,
                                    Throwable throwable) {

        log.error("AI service unavailable for document {}", documentId, throwable);

        return new ChatResponse(
                "AI service is temporarily unavailable. Please try again later."
        );
    }
}