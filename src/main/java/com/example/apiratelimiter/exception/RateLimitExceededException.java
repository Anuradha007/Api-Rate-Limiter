package com.example.apiratelimiter.exception;


public class RateLimitExceededException extends RuntimeException {
    
    private final int statusCode;
    
    public RateLimitExceededException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }
    
    public RateLimitExceededException(String message) {
        this(message, 429);
    }
    
    public int getStatusCode() {
        return statusCode;
    }
}