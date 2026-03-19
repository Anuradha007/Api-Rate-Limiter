package com.example.apiratelimiter.controller;

import com.example.apiratelimiter.exception.RateLimitExceededException;
import com.example.apiratelimiter.service.RateLimiterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for ApiController.
 * 
 * Tests the API endpoints and their rate limiting behavior.
 */
@ExtendWith(MockitoExtension.class)
class ApiControllerTest {
    
    private MockMvc mockMvc;
    
    @Mock
    private RateLimiterService rateLimiterService;
    
    @InjectMocks
    private ApiController apiController;
    
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(apiController).build();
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
        
        verify(rateLimiterService, times(1)).isRequestAllowed(anyString(), anyInt());
    }
    
    @Test
    void testProtectedEndpoint_ExceedsLimit() throws Exception {
        // Test that protected endpoint rejects requests exceeding limit
        when(rateLimiterService.isRequestAllowed(anyString(), anyInt())).thenReturn(false);
        
        mockMvc.perform(get("/api/protected")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isTooManyRequests());
        
        verify(rateLimiterService, times(1)).isRequestAllowed(anyString(), anyInt());
    }
    
    @Test
    void testSecureEndpoint_Allowed() throws Exception {
        // Test that secure endpoint allows requests within limit
        when(rateLimiterService.isRequestAllowed(anyString(), anyInt())).thenReturn(true);
        
        mockMvc.perform(get("/api/secure")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Request successful!"));
        
        verify(rateLimiterService, times(1)).isRequestAllowed(anyString(), anyInt());
    }
    
    @Test
    void testSecureEndpoint_ExceedsLimit() throws Exception {
        // Test that secure endpoint rejects requests exceeding limit
        when(rateLimiterService.isRequestAllowed(anyString(), anyInt())).thenReturn(false);
        
        mockMvc.perform(get("/api/secure")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isTooManyRequests());
        
        verify(rateLimiterService, times(1)).isRequestAllowed(anyString(), anyInt());
    }
    
    @Test
    void testStatusEndpoint() throws Exception {
        // Test that status endpoint is accessible
        mockMvc.perform(get("/api/status")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("API Rate Limiter is running"));
    }
    
    @Test
    void testMultipleRequestsToProtectedEndpoint() throws Exception {
        // Test multiple requests to the same endpoint
        when(rateLimiterService.isRequestAllowed(anyString(), anyInt()))
            .thenReturn(true)
            .thenReturn(true)
            .thenReturn(false);
        
        // First two requests should succeed
        mockMvc.perform(get("/api/protected")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        
        mockMvc.perform(get("/api/protected")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        
        // Third request should be rejected
        mockMvc.perform(get("/api/protected")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isTooManyRequests());
        
        verify(rateLimiterService, times(3)).isRequestAllowed(anyString(), anyInt());
    }
    
    @Test
    void testDifferentEndpointsIndependent() throws Exception {
        // Test that different endpoints have independent rate limits
        when(rateLimiterService.isRequestAllowed(anyString(), anyInt())).thenReturn(true);
        
        // Both endpoints should work independently
        mockMvc.perform(get("/api/protected")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        
        mockMvc.perform(get("/api/secure")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        
        verify(rateLimiterService, times(2)).isRequestAllowed(anyString(), anyInt());
    }
}