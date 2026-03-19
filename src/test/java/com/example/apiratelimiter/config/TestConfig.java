package com.example.apiratelimiter.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Test configuration for overriding beans in tests.
 * 
 * This configuration provides test-specific implementations
 * and overrides for testing purposes.
 */
@TestConfiguration
public class TestConfig {
    
    /**
     * Provides a test-specific RateLimiterConfig with relaxed settings.
     * 
     * @return configured RateLimiterConfig for testing
     */
    @Bean
    @Primary
    public RateLimiterConfig rateLimiterConfig() {
        RateLimiterConfig config = new RateLimiterConfig();
        config.setEnabled(true);
        config.setDefaultRequestsPerMinute(1000); // High limit for testing
        config.setTimeWindowMinutes(1);
        return config;
    }
}