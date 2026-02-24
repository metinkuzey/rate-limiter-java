package com.metinkuzey.ratelimiter.api.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class DemoController {

    @GetMapping("/public/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @GetMapping("/limited/hello")
    public ResponseEntity<Map<String, String>> limitedHello() {
        return ResponseEntity.ok(Map.of("message", "Request accepted by token bucket limiter"));
    }
}
