package com.example.apiratelimiter.service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.apiratelimiter.config.RateLimiterConfig;


@Service
public class RateLimiterService {
    
    @Autowired
    private RateLimiterConfig config;
    
    // Key: IP address, Value: Request count and timestamp
    private final ConcurrentHashMap<String, RequestInfo> requestCounts = new ConcurrentHashMap<>();
    
    /**
     * Check if a request from the given IP is allowed
     * @param ipAddress The IP address making the request
     * @return true if request is allowed, false otherwise
     */
    public boolean isRequestAllowed(String ipAddress) {
        if (!config.isEnabled()) {
            return true;
        }
        
        long currentTime = System.currentTimeMillis();
        long windowSizeMs = config.getTimeWindowMinutes() * 60 * 1000L;
        
        RequestInfo requestInfo = requestCounts.computeIfAbsent(ipAddress, k -> new RequestInfo());
        
        // Reset counter if we're in a new time window
        if (currentTime - requestInfo.getTimestamp() > windowSizeMs) {
            requestInfo.setCount(0);
            requestInfo.setTimestamp(currentTime);
        }
        
        // Check if request count exceeds limit
        if (requestInfo.getCount() >= config.getDefaultRequestsPerMinute()) {
            return false;
        }
        
        // Increment request count
        requestInfo.increment();
        return true;
    }
    
    /**
     * Get current request count for an IP address
     * @param ipAddress The IP address
     * @return Current request count
     */
    public int getRequestCount(String ipAddress) {
        RequestInfo requestInfo = requestCounts.get(ipAddress);
        return requestInfo != null ? requestInfo.getCount() : 0;
    }
    
    /**
     * Clear rate limiting data for an IP address
     * @param ipAddress The IP address to clear
     */
    public void clearRateLimit(String ipAddress) {
        requestCounts.remove(ipAddress);
    }
    
    /**
     * Internal class to store request information
     */
    private static class RequestInfo {
        private AtomicInteger count = new AtomicInteger(0);
        private volatile long timestamp = System.currentTimeMillis();
        
        public int getCount() {
            return count.get();
        }
        
        public void setCount(int count) {
            this.count.set(count);
        }
        
        public long getTimestamp() {
            return timestamp;
        }
        
        public void setTimestamp(long timestamp) {
            this.timestamp = timestamp;
        }
        
        public void increment() {
            count.incrementAndGet();
        }
    }
}