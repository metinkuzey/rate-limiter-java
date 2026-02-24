package com.metinkuzey.ratelimiter.domain.model;

public record TokenBucketState(double tokens, long lastRefillMillis) {
}
