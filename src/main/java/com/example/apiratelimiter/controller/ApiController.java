package com.example.apiratelimiter.controller;

import com.example.apiratelimiter.annotation.RateLimited;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller providing sample API endpoints.
 * 
 * This controller demonstrates the usage of rate limiting
 * with different configurations and scenarios.
 */
@RestController
@RequestMapping("/api")
public class ApiController {
    
    /**
     * Public endpoint without rate limiting.
     * 
     * @return success message
     */
    @GetMapping("/public")
    public String publicEndpoint() {
        return "This is a public endpoint without rate limiting";
    }
    
    /**
     * Protected endpoint with default rate limiting.
     * 
     * @return success message
     */
    @GetMapping("/protected")
    @RateLimited
    public String protectedEndpoint() {
        return "Request successful!";
    }
    
    /**
     * Secure endpoint with custom rate limiting configuration.
     * 
     * @return success message
     */
    @GetMapping("/secure")
    @RateLimited(
        message = "Custom error message for secure endpoint",
        statusCode = 429
    )
    public String secureEndpoint() {
        return "Request successful!";
    }
    
    /**
     * Status endpoint for health checks.
     * 
     * @return application status
     */
    @GetMapping("/status")
    public String status() {
        return "API Rate Limiter is running";
    }
}