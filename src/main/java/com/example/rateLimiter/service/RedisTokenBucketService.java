package com.example.rateLimiter.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisTokenBucketService {
    private static final int CAPACITY = 5;
    private static final int REFILL_TOKENS = 1;
    private static final long REFILL_INTERVAL_SECONDS = 10;
    private final StringRedisTemplate redisTemplate;
    public RedisTokenBucketService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean allowedRequest(String clientIp) {
        String key = "token_bucket:" + clientIp;
        Boolean exists = redisTemplate.hasKey(key);
        if(Boolean.FALSE.equals(exists)) {
            redisTemplate.opsForHash().put(key, "tokens", String.valueOf(CAPACITY - 1));
            redisTemplate.opsForHash().put(key, "lastRefillTime", String.valueOf(System.currentTimeMillis()));
            return true;
        }
        Object tokenObj = redisTemplate.opsForHash().get(key, "tokens");
        Object lastRefillObj = redisTemplate.opsForHash().get(key, "lastRefillTime");
        int tokens = Integer.parseInt(tokenObj.toString());
        long lastRefillTime = Long.parseLong(lastRefillObj.toString());
        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - lastRefillTime;
        long elapsedTimeSeconds = elapsedTime / 1000;
        long tokensToAdd = (elapsedTimeSeconds / REFILL_INTERVAL_SECONDS) * REFILL_TOKENS;
        tokens = Math.min(CAPACITY ,tokens + (int)tokensToAdd);
        if (tokens <= 0) {
            return false;
        }
        tokens--;
        redisTemplate.opsForHash().put(key, "tokens", String.valueOf(tokens));
        redisTemplate.opsForHash().put(key, "lastRefillTime", String.valueOf(currentTime));
        return true;
    }
}