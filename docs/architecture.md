# Day 03 Architecture Notes

This module applies clean boundaries around the token bucket limiter.

```mermaid
flowchart LR
    FILTER["api/filter"] --> APP["application/port/in"]
    APP --> DOMAIN["domain/model"]
    CFG["infrastructure/config"] --> APP
    REDIS["infrastructure/ratelimiter (redis)"] --> APP
    MEM["infrastructure/ratelimiter (in-memory)"] --> APP
```

## Flow summary

1. Incoming request hits `TokenBucketRateLimitFilter`.
2. Filter resolves key from `X-API-KEY` header or remote address.
3. Chosen rate limiter backend evaluates token bucket.
4. Allowed requests continue; rejected requests return HTTP `429` with `Retry-After`.
