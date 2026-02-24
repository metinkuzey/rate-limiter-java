package com.metinkuzey.ratelimiter.infrastructure.ratelimiter;

import com.metinkuzey.ratelimiter.application.port.in.RateLimiterUseCase;
import com.metinkuzey.ratelimiter.domain.exception.InvalidRateLimiterConfigException;
import com.metinkuzey.ratelimiter.domain.model.RateLimitDecision;
import com.metinkuzey.ratelimiter.infrastructure.time.TimeProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;

public class RedisTokenBucketRateLimiter implements RateLimiterUseCase {

    private static final String LUA = """
            local key = KEYS[1]
            local capacity = tonumber(ARGV[1])
            local refillTokens = tonumber(ARGV[2])
            local refillPeriodMillis = tonumber(ARGV[3])
            local now = tonumber(ARGV[4])

            local data = redis.call('HMGET', key, 'tokens', 'lastRefill')
            local tokens = tonumber(data[1])
            local lastRefill = tonumber(data[2])

            if not tokens then tokens = capacity end
            if not lastRefill then lastRefill = now end

            local elapsed = now - lastRefill
            if elapsed < 0 then elapsed = 0 end

            local refillRate = refillTokens / refillPeriodMillis
            local refilled = tokens + elapsed * refillRate
            if refilled > capacity then refilled = capacity end

            local allowed = 0
            local remaining = 0
            local retryAfter = 0

            if refilled >= 1 then
              allowed = 1
              remaining = math.floor(refilled - 1)
              tokens = refilled - 1
              lastRefill = now
            else
              allowed = 0
              remaining = 0
              local missing = 1 - refilled
              retryAfter = math.ceil((missing / refillRate) / 1000)
              if retryAfter < 1 then retryAfter = 1 end
              tokens = refilled
              lastRefill = now
            end

            redis.call('HMSET', key, 'tokens', tostring(tokens), 'lastRefill', tostring(lastRefill))
            local ttl = math.ceil((capacity / refillRate) + 1000)
            redis.call('PEXPIRE', key, ttl)

            return {allowed, remaining, retryAfter}
            """;

    private final int capacity;
    private final int refillTokens;
    private final long refillPeriodMillis;
    private final TimeProvider timeProvider;
    private final StringRedisTemplate redisTemplate;
    private final DefaultRedisScript<List> script;

    public RedisTokenBucketRateLimiter(
            int capacity,
            int refillTokens,
            long refillPeriodSeconds,
            TimeProvider timeProvider,
            StringRedisTemplate redisTemplate
    ) {
        if (capacity <= 0 || refillTokens <= 0 || refillPeriodSeconds <= 0) {
            throw new InvalidRateLimiterConfigException("capacity/refillTokens/refillPeriodSeconds must be > 0");
        }
        this.capacity = capacity;
        this.refillTokens = refillTokens;
        this.refillPeriodMillis = refillPeriodSeconds * 1000;
        this.timeProvider = timeProvider;
        this.redisTemplate = redisTemplate;
        this.script = new DefaultRedisScript<>();
        this.script.setScriptText(LUA);
        this.script.setResultType(List.class);
    }

    @Override
    public RateLimitDecision tryConsume(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("key must not be blank");
        }

        String redisKey = "rate-limit:bucket:" + key;
        List result = redisTemplate.execute(
                script,
                List.of(redisKey),
                String.valueOf(capacity),
                String.valueOf(refillTokens),
                String.valueOf(refillPeriodMillis),
                String.valueOf(timeProvider.nowMillis())
        );

        if (result == null || result.size() < 3) {
            throw new IllegalStateException("Redis rate limiter did not return expected result");
        }

        long allowed = toLong(result.get(0));
        long remaining = toLong(result.get(1));
        long retryAfter = toLong(result.get(2));

        return new RateLimitDecision(allowed == 1, remaining, retryAfter);
    }

    private long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(String.valueOf(value));
    }
}
