package com.example.apiratelimiter.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.apiratelimiter.annotation.RateLimited;
import com.example.apiratelimiter.service.RateLimiterService;


@RestController
@RequestMapping("/api")
public class ApiController {
    
    @Autowired
    private RateLimiterService rateLimiterService;
    
    
    @GetMapping("/public")
    public ResponseEntity<String> publicEndpoint() {
        return ResponseEntity.ok("This is a public endpoint without rate limiting");
    }
    
    
    @GetMapping("/protected")
    @RateLimited(message = "You have exceeded the allowed number of requests. Please wait before trying again.")
    public ResponseEntity<String> protectedEndpoint() {
        return ResponseEntity.ok("This is a rate-limited endpoint. Request successful!");
    }
    
    
    @GetMapping("/secure")
    @RateLimited(message = "Rate limit exceeded for secure endpoint", statusCode = 429)
    public ResponseEntity<String> secureEndpoint() {
        return ResponseEntity.ok("This is another rate-limited endpoint");
    }
    
   
    @GetMapping("/status")
    public ResponseEntity<String> getStatus() {
        return ResponseEntity.ok("Rate limiter is working correctly");
    }
}