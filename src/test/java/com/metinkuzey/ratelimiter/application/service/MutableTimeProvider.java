package com.metinkuzey.ratelimiter.application.service;

import com.metinkuzey.ratelimiter.infrastructure.time.TimeProvider;

class MutableTimeProvider implements TimeProvider {

    private long nowMillis;

    MutableTimeProvider(long nowMillis) {
        this.nowMillis = nowMillis;
    }

    @Override
    public long nowMillis() {
        return nowMillis;
    }

    void advanceMillis(long delta) {
        this.nowMillis += delta;
    }
}
