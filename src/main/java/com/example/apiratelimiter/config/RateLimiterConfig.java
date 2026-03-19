package com.example.apiratelimiter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;


@Data
@Configuration
@ConfigurationProperties(prefix = "rate-limiter")
public class RateLimiterConfig {
    
    
    private int defaultRequestsPerMinute = 60;
    
    private int timeWindowMinutes = 1;
      
    private boolean enabled = true;
    
    public int getDefaultRequestsPerMinute() {
        return defaultRequestsPerMinute;
    }
    
    public void setDefaultRequestsPerMinute(int defaultRequestsPerMinute) {
        this.defaultRequestsPerMinute = defaultRequestsPerMinute;
    }
    
    public int getTimeWindowMinutes() {
        return timeWindowMinutes;
    }
    
    public void setTimeWindowMinutes(int timeWindowMinutes) {
        this.timeWindowMinutes = timeWindowMinutes;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
