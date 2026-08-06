package com.example.rateLimiter.controller;

import com.example.rateLimiter.service.RedisTokenBucketService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/redis")
public class TokenBucketController {
    private final RedisTokenBucketService redisTokenBucketService;

    public TokenBucketController(RedisTokenBucketService redisTokenBucketService) {
        this.redisTokenBucketService = redisTokenBucketService;
    }

    @GetMapping("/token/test")
    public String test(HttpServletRequest request) {
        String clientIp = request.getRemoteAddr();
        boolean allowed = redisTokenBucketService.allowedRequest(clientIp);
        return "Allowed : " + allowed;
    }
}