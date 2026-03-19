package com.example.apiratelimiter.service;

import com.example.apiratelimiter.config.RateLimiterConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service for implementing rate limiting functionality.
 * 
 * This service provides thread-safe rate limiting using a sliding window
 * approach with IP-based request tracking and configurable limits.
 */
@Service
@Slf4j
public class RateLimiterService {
    
    @Autowired
    private RateLimiterConfig config;
    
    // Thread-safe map to store request counts per IP address
    private final ConcurrentHashMap<String, RequestCounter> requestCounters = new ConcurrentHashMap<>();
    
    /**
     * Checks if a request from the given IP address should be allowed.
     * 
     * @param ipAddress the IP address of the client
     * @param requestsPerMinute the number of requests allowed per minute (or -1 for default)
     * @return true if the request should be allowed, false otherwise
     */
    public boolean isRequestAllowed(String ipAddress, int requestsPerMinute) {
        if (!config.isEnabled()) {
            return true;
        }
        
        int limit = requestsPerMinute > 0 ? requestsPerMinute : config.getDefaultRequestsPerMinute();
        long currentTime = System.currentTimeMillis();
        long windowStart = currentTime - (config.getTimeWindowMinutes() * 60 * 1000);
        
        RequestCounter counter = requestCounters.computeIfAbsent(ipAddress, k -> new RequestCounter());
        
        // Clean up old entries outside the time window
        if (counter.getLastRequestTime() < windowStart) {
            counter.reset();
        }
        
        // Check if the request is within the time window
        if (counter.getLastRequestTime() >= windowStart) {
            // Check if limit is exceeded
            if (counter.getRequestCount() >= limit) {
                log.warn("Rate limit exceeded for IP: {}, requests: {}, limit: {}", 
                        ipAddress, counter.getRequestCount(), limit);
                return false;
            }
            counter.increment();
        } else {
            // Start a new time window
            counter.setRequestCount(1);
        }
        
        counter.setLastRequestTime(currentTime);
        log.debug("Request allowed for IP: {}, current count: {}", ipAddress, counter.getRequestCount());
        return true;
    }
    
    /**
     * Inner class to track request counts and timestamps for each IP.
     */
    private static class RequestCounter {
        private final AtomicInteger requestCount = new AtomicInteger(0);
        private volatile long lastRequestTime = 0;
        
        public int getRequestCount() {
            return requestCount.get();
        }
        
        public void setRequestCount(int count) {
            requestCount.set(count);
        }
        
        public void increment() {
            requestCount.incrementAndGet();
        }
        
        public long getLastRequestTime() {
            return lastRequestTime;
        }
        
        public void setLastRequestTime(long time) {
            lastRequestTime = time;
        }
        
        public void reset() {
            requestCount.set(0);
            lastRequestTime = 0;
        }
    }
}