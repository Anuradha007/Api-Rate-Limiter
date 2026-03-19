package com.example.apiratelimiter.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;


@TestConfiguration
public class TestConfig {
    
    @Bean
    public RateLimiterConfig rateLimiterConfig() {
        RateLimiterConfig config = new RateLimiterConfig();
        config.setDefaultRequestsPerMinute(5); // Lower limit for testing
        config.setTimeWindowMinutes(1);
        config.setEnabled(true);
        return config;
    }
}