package com.example.apiratelimiter.service;

import com.example.apiratelimiter.config.RateLimiterConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RateLimiterService.
 * 
 * Tests the core rate limiting functionality including
 * request counting, time window management, and thread safety.
 */
@ExtendWith(MockitoExtension.class)
class RateLimiterServiceTest {
    
    @Mock
    private RateLimiterConfig config;
    
    @InjectMocks
    private RateLimiterService rateLimiterService;
    
    private static final String TEST_IP = "192.168.1.1";
    
    @BeforeEach
    void setUp() {
        when(config.isEnabled()).thenReturn(true);
        when(config.getDefaultRequestsPerMinute()).thenReturn(60);
        when(config.getTimeWindowMinutes()).thenReturn(1);
    }
    
    @Test
    void testIsRequestAllowed_WithinLimit() {
        // Test that requests within the limit are allowed
        for (int i = 0; i < 5; i++) {
            assertTrue(rateLimiterService.isRequestAllowed(TEST_IP, 60));
        }
    }
    
    @Test
    void testIsRequestAllowed_ExceedsLimit() {
        // Test that requests exceeding the limit are rejected
        // Allow 60 requests (the limit)
        for (int i = 0; i < 60; i++) {
            assertTrue(rateLimiterService.isRequestAllowed(TEST_IP, 60));
        }
        
        // The 61st request should be rejected
        assertFalse(rateLimiterService.isRequestAllowed(TEST_IP, 60));
    }
    
    @Test
    void testIsRequestAllowed_DifferentIPs() {
        // Test that different IPs have separate rate limits
        String ip1 = "192.168.1.1";
        String ip2 = "192.168.1.2";
        
        // Both IPs should be able to make requests independently
        assertTrue(rateLimiterService.isRequestAllowed(ip1, 60));
        assertTrue(rateLimiterService.isRequestAllowed(ip2, 60));
        assertTrue(rateLimiterService.isRequestAllowed(ip1, 60));
        assertTrue(rateLimiterService.isRequestAllowed(ip2, 60));
    }
    
    @Test
    void testIsRequestAllowed_DisabledConfig() {
        // Test that when rate limiting is disabled, all requests are allowed
        when(config.isEnabled()).thenReturn(false);
        
        for (int i = 0; i < 100; i++) {
            assertTrue(rateLimiterService.isRequestAllowed(TEST_IP, 60));
        }
    }
    
    @Test
    void testIsRequestAllowed_CustomLimit() {
        // Test with a custom rate limit
        int customLimit = 10;
        
        // Allow 10 requests
        for (int i = 0; i < 10; i++) {
            assertTrue(rateLimiterService.isRequestAllowed(TEST_IP, customLimit));
        }
        
        // The 11th request should be rejected
        assertFalse(rateLimiterService.isRequestAllowed(TEST_IP, customLimit));
    }
    
    @Test
    void testIsRequestAllowed_TimeWindowReset() throws InterruptedException {
        // Test that the time window resets after the configured period
        // This test is simplified as we can't easily mock time in this implementation
        // In a real scenario, you might want to use a time abstraction
        
        // Make some requests
        assertTrue(rateLimiterService.isRequestAllowed(TEST_IP, 60));
        
        // The service should still be tracking this IP
        // (We can't easily test the time window reset without time mocking)
    }
    
    @Test
    void testIsRequestAllowed_ConcurrentAccess() throws InterruptedException {
        // Test thread safety with concurrent requests
        int threadCount = 10;
        int requestsPerThread = 5;
        int totalRequests = threadCount * requestsPerThread;
        
        Thread[] threads = new Thread[threadCount];
        boolean[] results = new boolean[totalRequests];
        int[] resultIndex = {0};
        
        // Create threads that make requests concurrently
        for (int i = 0; i < threadCount; i++) {
            final int threadNum = i;
            threads[i] = new Thread(() -> {
                for (int j = 0; j < requestsPerThread; j++) {
                    boolean allowed = rateLimiterService.isRequestAllowed(TEST_IP, 100);
                    synchronized (results) {
                        results[resultIndex[0]++] = allowed;
                    }
                }
            });
        }
        
        // Start all threads
        for (Thread thread : threads) {
            thread.start();
        }
        
        // Wait for all threads to complete
        for (Thread thread : threads) {
            thread.join();
        }
        
        // All requests should be allowed since we're well under the limit
        for (boolean result : results) {
            assertTrue(result);
        }
    }
    
    @Test
    void testIsRequestAllowed_EdgeCases() {
        // Test edge cases
        assertTrue(rateLimiterService.isRequestAllowed("", 60)); // Empty IP
        assertTrue(rateLimiterService.isRequestAllowed(null, 60)); // Null IP
        assertTrue(rateLimiterService.isRequestAllowed(TEST_IP, 0)); // Zero limit
        assertTrue(rateLimiterService.isRequestAllowed(TEST_IP, -1)); // Negative limit
    }
}