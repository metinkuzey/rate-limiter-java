package com.metinkuzey.ratelimiter.domain.model;

public record RateLimitDecision(boolean allowed, long remainingTokens, long retryAfterSeconds) {
}
