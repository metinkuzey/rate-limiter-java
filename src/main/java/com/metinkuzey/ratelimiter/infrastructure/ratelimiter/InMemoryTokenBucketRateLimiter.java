package com.metinkuzey.ratelimiter.infrastructure.ratelimiter;

import com.metinkuzey.ratelimiter.application.port.in.RateLimiterUseCase;
import com.metinkuzey.ratelimiter.application.service.TokenBucketAlgorithm;
import com.metinkuzey.ratelimiter.domain.exception.InvalidRateLimiterConfigException;
import com.metinkuzey.ratelimiter.domain.model.RateLimitDecision;
import com.metinkuzey.ratelimiter.domain.model.TokenBucketState;
import com.metinkuzey.ratelimiter.infrastructure.time.TimeProvider;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public class InMemoryTokenBucketRateLimiter implements RateLimiterUseCase {

    private final int capacity;
    private final int refillTokens;
    private final long refillPeriodMillis;
    private final TimeProvider timeProvider;
    private final ConcurrentHashMap<String, TokenBucketState> buckets;

    public InMemoryTokenBucketRateLimiter(int capacity, int refillTokens, long refillPeriodSeconds, TimeProvider timeProvider) {
        if (capacity <= 0 || refillTokens <= 0 || refillPeriodSeconds <= 0) {
            throw new InvalidRateLimiterConfigException("capacity/refillTokens/refillPeriodSeconds must be > 0");
        }
        this.capacity = capacity;
        this.refillTokens = refillTokens;
        this.refillPeriodMillis = refillPeriodSeconds * 1000;
        this.timeProvider = timeProvider;
        this.buckets = new ConcurrentHashMap<>();
    }

    @Override
    public RateLimitDecision tryConsume(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("key must not be blank");
        }

        long now = timeProvider.nowMillis();
        AtomicReference<RateLimitDecision> decisionRef = new AtomicReference<>();

        buckets.compute(key, (k, oldState) -> {
            TokenBucketState initial = oldState == null ? new TokenBucketState(capacity, now) : oldState;
            TokenBucketAlgorithm.Result result = TokenBucketAlgorithm.consume(
                    initial,
                    now,
                    capacity,
                    refillTokens,
                    refillPeriodMillis
            );
            decisionRef.set(result.decision());
            return result.state();
        });

        RateLimitDecision decision = decisionRef.get();
        if (decision == null) {
            throw new IllegalStateException("Rate limiter decision was not computed");
        }
        return decision;
    }
}
