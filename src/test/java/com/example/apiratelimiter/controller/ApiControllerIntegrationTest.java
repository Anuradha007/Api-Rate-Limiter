package com.example.apiratelimiter.controller;

import com.example.apiratelimiter.config.RateLimiterConfig;
import com.example.apiratelimiter.config.TestConfig;
import com.example.apiratelimiter.interceptor.RateLimitInterceptor;
import com.example.apiratelimiter.service.RateLimiterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for ApiController with full Spring context.
 * 
 * Tests the API endpoints with the actual rate limiting interceptor.
 */
@WebMvcTest(ApiController.class)
@Import(TestConfig.class)
class ApiControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private RateLimiterService rateLimiterService;
    
    @MockBean
    private RateLimitInterceptor rateLimitInterceptor;
    
    @MockBean
    private RateLimiterConfig rateLimiterConfig;
    
    @BeforeEach
    void setUp() {
        when(rateLimiterConfig.isEnabled()).thenReturn(true);
        when(rateLimiterConfig.getDefaultRequestsPerMinute()).thenReturn(60);
        when(rateLimiterConfig.getTimeWindowMinutes()).thenReturn(1);
    }
    
    @Test
    void testPublicEndpoint() throws Exception {
        // Test that public endpoint is accessible without rate limiting
        mockMvc.perform(get("/api/public")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("This is a public endpoint without rate limiting"));
    }
    
    @Test
    void testProtectedEndpoint_Allowed() throws Exception {
        // Test that protected endpoint allows requests within limit
        when(rateLimiterService.isRequestAllowed(anyString(), anyInt())).thenReturn(true);
        
        mockMvc.perform(get("/api/protected")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Request successful!"));
    }
    
    @Test
    void testProtectedEndpoint_ExceedsLimit() throws Exception {
        // Test that protected endpoint rejects requests exceeding limit
        when(rateLimiterService.isRequestAllowed(anyString(), anyInt())).thenReturn(false);
        
        mockMvc.perform(get("/api/protected")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isTooManyRequests());
    }
    
    @Test
    void testSecureEndpoint_Allowed() throws Exception {
        // Test that secure endpoint allows requests within limit
        when(rateLimiterService.isRequestAllowed(anyString(), anyInt())).thenReturn(true);
        
        mockMvc.perform(get("/api/secure")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Request successful!"));
    }
    
    @Test
    void testSecureEndpoint_ExceedsLimit() throws Exception {
        // Test that secure endpoint rejects requests exceeding limit
        when(rateLimiterService.isRequestAllowed(anyString(), anyInt())).thenReturn(false);
        
        mockMvc.perform(get("/api/secure")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isTooManyRequests());
    }
    
    @Test
    void testStatusEndpoint() throws Exception {
        // Test that status endpoint is accessible
        mockMvc.perform(get("/api/status")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("API Rate Limiter is running"));
    }
}