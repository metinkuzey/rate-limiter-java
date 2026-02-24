package com.metinkuzey.ratelimiter.infrastructure.time;

@FunctionalInterface
public interface TimeProvider {

    long nowMillis();
}
