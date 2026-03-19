package com.example.apiratelimiter.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for rate limiting functionality.
 * 
 * This class defines the configurable parameters for the rate limiter
 * including default request limits and time window settings.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "rate-limiter")
public class RateLimiterConfig {
    
    /**
     * Whether rate limiting is enabled globally.
     */
    private boolean enabled = true;
    
    /**
     * Default number of requests allowed per minute.
     */
    private int defaultRequestsPerMinute = 60;
    
    /**
     * Time window in minutes for rate limiting calculations.
     */
    private int timeWindowMinutes = 1;
}