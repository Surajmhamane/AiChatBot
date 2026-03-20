package com.chatwithdocument.backend.config;

import io.github.bucket4j.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter implements Filter {

    private final ConcurrentHashMap<String, Bucket> cache =
            new ConcurrentHashMap<>();

    private Bucket newBucket() {

    return Bucket.builder()
            .addLimit(
                    Bandwidth.builder()
                            .capacity(10) // 10 requests
                            .refillGreedy(10, Duration.ofMinutes(1))
                            .build()
            )
            .build();
    }

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest =
                (HttpServletRequest) request;

        String path = httpRequest.getRequestURI();

        // Only protect AI endpoint
        if (path.startsWith("/chat/ask")) {

            Authentication auth =
                    SecurityContextHolder.getContext()
                            .getAuthentication();

            String key =
                    (auth != null && auth.isAuthenticated())
                            ? auth.getName()
                            : httpRequest.getRemoteAddr();

            Bucket bucket =
                    cache.computeIfAbsent(key, k -> newBucket());

            if (!bucket.tryConsume(1)) {

                HttpServletResponse httpResponse =
                        (HttpServletResponse) response;

                httpResponse.setContentType("application/json");
                httpResponse.getWriter().write("""
                {
                "status": 429,
                "error": "TOO_MANY_REQUESTS",
                "message": "Rate limit exceeded. Try again later."
                }
                """);
                return;
            }
        }

        chain.doFilter(request, response);
    }
}