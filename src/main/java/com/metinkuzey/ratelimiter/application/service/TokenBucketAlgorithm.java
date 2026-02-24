package com.metinkuzey.ratelimiter.application.service;

import com.metinkuzey.ratelimiter.domain.model.RateLimitDecision;
import com.metinkuzey.ratelimiter.domain.model.TokenBucketState;

public final class TokenBucketAlgorithm {

    private TokenBucketAlgorithm() {
    }

    public static Result consume(
            TokenBucketState current,
            long nowMillis,
            int capacity,
            int refillTokens,
            long refillPeriodMillis
    ) {
        double refillRatePerMs = (double) refillTokens / refillPeriodMillis;

        double elapsedMillis = Math.max(0L, nowMillis - current.lastRefillMillis());
        double refilled = Math.min(capacity, current.tokens() + elapsedMillis * refillRatePerMs);

        if (refilled >= 1.0d) {
            double updatedTokens = refilled - 1.0d;
            TokenBucketState state = new TokenBucketState(updatedTokens, nowMillis);
            RateLimitDecision decision = new RateLimitDecision(true, (long) Math.floor(updatedTokens), 0);
            return new Result(state, decision);
        }

        double missingTokens = 1.0d - refilled;
        long retryAfterMillis = (long) Math.ceil(missingTokens / refillRatePerMs);
        long retryAfterSeconds = Math.max(1L, (long) Math.ceil(retryAfterMillis / 1000.0));

        TokenBucketState state = new TokenBucketState(refilled, nowMillis);
        RateLimitDecision decision = new RateLimitDecision(false, 0, retryAfterSeconds);
        return new Result(state, decision);
    }

    public record Result(TokenBucketState state, RateLimitDecision decision) {
    }
}
