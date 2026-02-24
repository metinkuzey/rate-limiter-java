package com.metinkuzey.ratelimiter.application.service;

import com.metinkuzey.ratelimiter.domain.model.TokenBucketState;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TokenBucketAlgorithmTest {

    @Test
    void shouldAllowWhenAtLeastOneTokenAvailable() {
        TokenBucketState state = new TokenBucketState(3, 1_000);

        var result = TokenBucketAlgorithm.consume(state, 1_000, 5, 5, 60_000);

        assertThat(result.decision().allowed()).isTrue();
        assertThat(result.decision().remainingTokens()).isEqualTo(2);
    }

    @Test
    void shouldRejectWhenNoTokensAndComputeRetryAfter() {
        TokenBucketState state = new TokenBucketState(0, 1_000);

        var result = TokenBucketAlgorithm.consume(state, 1_000, 5, 5, 60_000);

        assertThat(result.decision().allowed()).isFalse();
        assertThat(result.decision().retryAfterSeconds()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void shouldRefillOverTime() {
        TokenBucketState state = new TokenBucketState(0, 0);

        var result = TokenBucketAlgorithm.consume(state, 12_000, 5, 5, 60_000);

        assertThat(result.decision().allowed()).isTrue();
    }
}
