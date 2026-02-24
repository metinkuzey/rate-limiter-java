package com.metinkuzey.ratelimiter.infrastructure.time;

import org.springframework.stereotype.Component;

@Component
public class SystemTimeProvider implements TimeProvider {

    @Override
    public long nowMillis() {
        return System.currentTimeMillis();
    }
}
