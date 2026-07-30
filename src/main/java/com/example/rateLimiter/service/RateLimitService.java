package com.example.rateLimiter.service;

import com.example.rateLimiter.model.RateLimitInfo;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {
    private final ConcurrentHashMap<String, RateLimitInfo> requestMap = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS = 5;
    private static final long WINDOW_DURATION = 60_000;

    public boolean allowRequests(String clientIp) {
        long currentTime = System.currentTimeMillis();
        RateLimitInfo info = requestMap.get(clientIp);
        if(info == null) {
            requestMap.put(clientIp, new RateLimitInfo(1, currentTime));
            return true;
        }
        synchronized (info) {
            if (currentTime - info.getWindowStartTime() >= WINDOW_DURATION) {
                info.setRequestCount(1);
                info.setWindowStartTime(currentTime);
                return true;
            }
            if (info.getRequestCount() < MAX_REQUESTS) {
                info.setRequestCount(info.getRequestCount() + 1);
                return true;
            }
            return false;
        }
    }
}
