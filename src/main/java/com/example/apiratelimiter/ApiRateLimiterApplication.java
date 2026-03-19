package com.example.apiratelimiter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for the API Rate Limiter.
 * 
 * This Spring Boot application provides rate limiting functionality
 * for API endpoints with configurable limits and global exception handling.
 */
@SpringBootApplication
public class ApiRateLimiterApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiRateLimiterApplication.class, args);
    }
}