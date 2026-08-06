package com.example.rateLimiter.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RedisRateLimitService {
    private final StringRedisTemplate stringRedisTemplate;

    public RedisRateLimitService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }
    private static final int MAX_REQUESTS = 5;
    private static final long WINDOW_DURATION = 60;

    public boolean allowedRequest(String clientIp) {
        String key = "rate_limit:" + clientIp;
        Long count = stringRedisTemplate.opsForValue().increment(key);
        if(count != null && count == 1) {
            stringRedisTemplate.expire(key, Duration.ofSeconds(WINDOW_DURATION));
        }
        return count != null && count <= MAX_REQUESTS;
    }
}
