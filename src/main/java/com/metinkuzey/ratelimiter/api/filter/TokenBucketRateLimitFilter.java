package com.metinkuzey.ratelimiter.api.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.metinkuzey.ratelimiter.application.port.in.RateLimiterUseCase;
import com.metinkuzey.ratelimiter.domain.model.RateLimitDecision;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;

@Component
public class TokenBucketRateLimitFilter extends OncePerRequestFilter {

    private final RateLimiterUseCase rateLimiter;
    private final ObjectMapper objectMapper;

    public TokenBucketRateLimitFilter(RateLimiterUseCase rateLimiter, ObjectMapper objectMapper) {
        this.rateLimiter = rateLimiter;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/v1/limited/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String key = resolveClientKey(request);
        RateLimitDecision decision = rateLimiter.tryConsume(key);

        response.setHeader("X-RateLimit-Remaining", String.valueOf(decision.remainingTokens()));

        if (decision.allowed()) {
            filterChain.doFilter(request, response);
            return;
        }

        response.setStatus(429);
        response.setHeader("Retry-After", String.valueOf(decision.retryAfterSeconds()));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        var payload = Map.of(
                "timestamp", Instant.now().toString(),
                "status", 429,
                "error", "Too Many Requests",
                "message", "Rate limit exceeded",
                "retryAfterSeconds", decision.retryAfterSeconds(),
                "path", request.getRequestURI()
        );
        objectMapper.writeValue(response.getOutputStream(), payload);
    }

    private String resolveClientKey(HttpServletRequest request) {
        String apiKey = request.getHeader("X-API-KEY");
        if (apiKey != null && !apiKey.isBlank()) {
            return apiKey.trim();
        }
        return request.getRemoteAddr();
    }
}
