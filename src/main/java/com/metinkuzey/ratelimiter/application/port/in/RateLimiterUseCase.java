package com.metinkuzey.ratelimiter.application.port.in;

import com.metinkuzey.ratelimiter.domain.model.RateLimitDecision;

public interface RateLimiterUseCase {

    RateLimitDecision tryConsume(String key);
}
