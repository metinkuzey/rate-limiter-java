package com.metinkuzey.ratelimiter.application.service;

import com.metinkuzey.ratelimiter.infrastructure.ratelimiter.InMemoryTokenBucketRateLimiter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryTokenBucketRateLimiterTest {

    @Test
    void shouldRateLimitAfterCapacityIsConsumed() {
        MutableTimeProvider timeProvider = new MutableTimeProvider(0);
        InMemoryTokenBucketRateLimiter limiter = new InMemoryTokenBucketRateLimiter(2, 2, 60, timeProvider);

        assertThat(limiter.tryConsume("client-1").allowed()).isTrue();
        assertThat(limiter.tryConsume("client-1").allowed()).isTrue();
        assertThat(limiter.tryConsume("client-1").allowed()).isFalse();
    }

    @Test
    void shouldRefillAfterPeriodProgresses() {
        MutableTimeProvider timeProvider = new MutableTimeProvider(0);
        InMemoryTokenBucketRateLimiter limiter = new InMemoryTokenBucketRateLimiter(1, 1, 1, timeProvider);

        assertThat(limiter.tryConsume("client-1").allowed()).isTrue();
        assertThat(limiter.tryConsume("client-1").allowed()).isFalse();

        timeProvider.advanceMillis(1_100);

        assertThat(limiter.tryConsume("client-1").allowed()).isTrue();
    }

    @Test
    void shouldRejectBlankKey() {
        MutableTimeProvider timeProvider = new MutableTimeProvider(0);
        InMemoryTokenBucketRateLimiter limiter = new InMemoryTokenBucketRateLimiter(1, 1, 1, timeProvider);

        assertThatThrownBy(() -> limiter.tryConsume(" "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
