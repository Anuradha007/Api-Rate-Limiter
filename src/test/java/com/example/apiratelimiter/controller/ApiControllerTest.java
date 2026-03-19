package com.example.apiratelimiter.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import com.example.apiratelimiter.ApiRateLimiterApplication;
import com.example.apiratelimiter.config.RateLimiterConfig;
import com.example.apiratelimiter.service.RateLimiterService;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;


@WebMvcTest(ApiController.class)
@ContextConfiguration(classes = {ApiRateLimiterApplication.class})
class ApiControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private RateLimiterService rateLimiterService;
    
    @MockBean
    private RateLimiterConfig rateLimiterConfig;
    
    @Test
    void testPublicEndpoint_ShouldReturnSuccess() throws Exception {
    
        mockMvc.perform(get("/api/public")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("This is a public endpoint without rate limiting"));
    }
    
    @Test
    void testProtectedEndpoint_WithinLimit_ShouldReturnSuccess() throws Exception {
        
        when(rateLimiterService.isRequestAllowed(anyString())).thenReturn(true);
        
        
        mockMvc.perform(get("/api/protected")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("This is a rate-limited endpoint. Request successful!"));
    }
    
    @Test
    void testProtectedEndpoint_ExceedsLimit_ShouldReturnTooManyRequests() throws Exception {
        
        when(rateLimiterService.isRequestAllowed(anyString())).thenReturn(false);
        
        
        mockMvc.perform(get("/api/protected")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error").value("Too Many Requests"))
                .andExpect(jsonPath("$.message").value("You have exceeded the allowed number of requests. Please wait before trying again."));
    }
    
    @Test
    void testSecureEndpoint_ExceedsLimit_ShouldReturnCustomError() throws Exception {
        
        when(rateLimiterService.isRequestAllowed(anyString())).thenReturn(false);
        
        
        mockMvc.perform(get("/api/secure")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error").value("Too Many Requests"))
                .andExpect(jsonPath("$.message").value("Rate limit exceeded for secure endpoint"));
    }
    
    @Test
    void testStatusEndpoint_ShouldReturnSuccess() throws Exception {
        
        mockMvc.perform(get("/api/status")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Rate limiter is working correctly"));
    }
}