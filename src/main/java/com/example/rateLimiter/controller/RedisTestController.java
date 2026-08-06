package com.example.rateLimiter.controller;

import com.example.rateLimiter.service.RedisRateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/redis")
public class RedisTestController {
    private final StringRedisTemplate stringRedisTemplate;
    private final RedisRateLimitService redisRateLimitService;

    public RedisTestController(StringRedisTemplate stringRedisTemplate, RedisRateLimitService redisRateLimitService){
        this.stringRedisTemplate = stringRedisTemplate;
        this.redisRateLimitService = redisRateLimitService;
    }
    @GetMapping("/test")
    public String testRedis(HttpServletRequest request) {
        String clientIp = request.getRemoteAddr();
        boolean allowed = redisRateLimitService.allowedRequest(clientIp);
        return "Allowed : " + allowed;
    }
}
