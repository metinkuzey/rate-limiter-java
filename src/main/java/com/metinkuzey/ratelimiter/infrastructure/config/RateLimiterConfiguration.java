package com.metinkuzey.ratelimiter.infrastructure.config;

import com.metinkuzey.ratelimiter.application.port.in.RateLimiterUseCase;
import com.metinkuzey.ratelimiter.infrastructure.ratelimiter.InMemoryTokenBucketRateLimiter;
import com.metinkuzey.ratelimiter.infrastructure.ratelimiter.RedisTokenBucketRateLimiter;
import com.metinkuzey.ratelimiter.infrastructure.time.TimeProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
@EnableConfigurationProperties(RateLimiterProperties.class)
public class RateLimiterConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "rate-limiter", name = "backend", havingValue = "in-memory", matchIfMissing = true)
    public RateLimiterUseCase inMemoryRateLimiter(RateLimiterProperties properties, TimeProvider timeProvider) {
        return new InMemoryTokenBucketRateLimiter(
                properties.getCapacity(),
                properties.getRefillTokens(),
                properties.getRefillPeriodSeconds(),
                timeProvider
        );
    }

    @Bean
    @ConditionalOnProperty(prefix = "rate-limiter", name = "backend", havingValue = "redis")
    public RateLimiterUseCase redisRateLimiter(
            RateLimiterProperties properties,
            TimeProvider timeProvider,
            StringRedisTemplate redisTemplate
    ) {
        return new RedisTokenBucketRateLimiter(
                properties.getCapacity(),
                properties.getRefillTokens(),
                properties.getRefillPeriodSeconds(),
                timeProvider,
                redisTemplate
        );
    }
}
