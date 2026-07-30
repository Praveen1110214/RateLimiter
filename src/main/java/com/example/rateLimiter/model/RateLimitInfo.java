package com.example.rateLimiter.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RateLimitInfo {
    private int requestCount;
    private long windowStartTime;
}