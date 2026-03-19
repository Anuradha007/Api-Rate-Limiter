package com.example.apiratelimiter.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.apiratelimiter.config.RateLimiterConfig;


class RateLimiterServiceTest {
    
    private RateLimiterService rateLimiterService;
    private RateLimiterConfig config;
    
    private static final String TEST_IP = "192.168.1.1";
    
    @BeforeEach
    void setUp() {
        config = new RateLimiterConfig();
        config.setEnabled(true);
        config.setDefaultRequestsPerMinute(5);
        config.setTimeWindowMinutes(1);
        
        rateLimiterService = new RateLimiterService();

        try {
            java.lang.reflect.Field configField = RateLimiterService.class.getDeclaredField("config");
            configField.setAccessible(true);
            configField.set(rateLimiterService, config);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set config field", e);
        }
    }
    
    @Test
    void testIsRequestAllowed_WhenRateLimitingDisabled_ShouldAllowAllRequests() {
        
        config.setEnabled(false);
        
        for (int i = 0; i < 10; i++) {
            assertTrue(rateLimiterService.isRequestAllowed(TEST_IP));
        }
    }
    
    @Test
    void testIsRequestAllowed_WithinLimit_ShouldAllowRequests() {
    
        for (int i = 0; i < 5; i++) {
            assertTrue(rateLimiterService.isRequestAllowed(TEST_IP));
        }
    }
    
    @Test
    void testIsRequestAllowed_ExceedsLimit_ShouldRejectRequests() {
    
        for (int i = 0; i < 5; i++) {
            assertTrue(rateLimiterService.isRequestAllowed(TEST_IP));
        }
        
    
        assertFalse(rateLimiterService.isRequestAllowed(TEST_IP));
    }
    
    @Test
    void testIsRequestAllowed_DifferentIPs_ShouldTrackSeparately() {
        
        for (int i = 0; i < 5; i++) {
            assertTrue(rateLimiterService.isRequestAllowed(TEST_IP));
        }
        
        assertTrue(rateLimiterService.isRequestAllowed("192.168.1.2"));
    }
    
    @Test
    void testGetRequestCount_WhenNoRequests_ShouldReturnZero() {
        
        int count = rateLimiterService.getRequestCount(TEST_IP);
        
        
        assertEquals(0, count);
    }
    
    @Test
    void testGetRequestCount_WhenRequestsMade_ShouldReturnCorrectCount() {
    
        rateLimiterService.isRequestAllowed(TEST_IP);
        rateLimiterService.isRequestAllowed(TEST_IP);
        
        assertEquals(2, rateLimiterService.getRequestCount(TEST_IP));
    }
    
    @Test
    void testClearRateLimit_WhenCalled_ShouldResetCounter() {
        
        rateLimiterService.isRequestAllowed(TEST_IP);
        rateLimiterService.isRequestAllowed(TEST_IP);
        
        
        rateLimiterService.clearRateLimit(TEST_IP);
        
        
        assertEquals(0, rateLimiterService.getRequestCount(TEST_IP));
    }
    
    @Test
    void testIsRequestAllowed_AfterTimeWindowReset_ShouldAllowRequests() throws InterruptedException {
    
        config.setTimeWindowMinutes(0); // Immediate reset
        
        for (int i = 0; i < 5; i++) {
            assertTrue(rateLimiterService.isRequestAllowed(TEST_IP));
        }
        
        Thread.sleep(100);
        
        assertTrue(rateLimiterService.isRequestAllowed(TEST_IP));
    }
}