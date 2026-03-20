package com.chatwithdocument.backend.config;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.*;

import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.http.HttpHeaders;

import java.time.Duration;

@Configuration
@Slf4j
public class WebClientConfig {

    @Value("${ai.base-url}")
    private String aiBaseUrl;

    @SuppressWarnings("null")
@Bean
    public WebClient webClient() {

        ConnectionProvider connectionProvider =
                ConnectionProvider.builder("ai-service-pool")
                        .maxConnections(50)
                        .pendingAcquireTimeout(Duration.ofSeconds(30))
                        .build();

        HttpClient httpClient =
                HttpClient.create(connectionProvider)
                        .responseTimeout(Duration.ofSeconds(60))
                        .compress(true);

        return WebClient.builder()
                .baseUrl(aiBaseUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))

                // Default headers
                .defaultHeader(HttpHeaders.CONTENT_TYPE, "application/json")

                // Request logging
                .filter(logRequest())

                // Response logging
                .filter(logResponse())

                .build();
    }

    private ExchangeFilterFunction logRequest() {

        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {

            log.debug(
                    "AI REQUEST → {} {}",
                    clientRequest.method(),
                    clientRequest.url()
            );

            return reactor.core.publisher.Mono.just(clientRequest);
        });
    }

    private ExchangeFilterFunction logResponse() {

        return ExchangeFilterFunction.ofResponseProcessor(clientResponse -> {

            log.debug(
                    "AI RESPONSE ← status={}",
                    clientResponse.statusCode()
            );

            return reactor.core.publisher.Mono.just(clientResponse);
        });
    }
}