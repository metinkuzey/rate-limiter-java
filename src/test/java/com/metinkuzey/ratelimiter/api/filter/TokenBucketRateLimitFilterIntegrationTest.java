package com.metinkuzey.ratelimiter.api.filter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "rate-limiter.backend=in-memory",
        "rate-limiter.capacity=2",
        "rate-limiter.refill-tokens=2",
        "rate-limiter.refill-period-seconds=60"
})
@AutoConfigureMockMvc
class TokenBucketRateLimitFilterIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturn429AfterLimitExceeded() throws Exception {
        String key = "test-key-1";

        mockMvc.perform(get("/api/v1/limited/hello").header("X-API-KEY", key))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/limited/hello").header("X-API-KEY", key))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/limited/hello").header("X-API-KEY", key))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.error").value("Too Many Requests"));
    }

    @Test
    void shouldBypassLimiterForPublicEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/public/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }
}
