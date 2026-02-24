package com.metinkuzey.ratelimiter.domain.exception;

public class InvalidRateLimiterConfigException extends RuntimeException {

    public InvalidRateLimiterConfigException(String message) {
        super(message);
    }
}
