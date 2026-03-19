package com.example.apiratelimiter.exception;

/**
 * Custom exception thrown when rate limit is exceeded.
 * 
 * This exception is thrown by the rate limiting interceptor
 * when a client exceeds their allowed number of requests.
 */
public class RateLimitExceededException extends RuntimeException {
    
    private final int statusCode;
    
    /**
     * Constructs a new RateLimitExceededException with the specified message and status code.
     * 
     * @param message the error message
     * @param statusCode the HTTP status code to return
     */
    public RateLimitExceededException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }
    
    /**
     * Gets the HTTP status code associated with this exception.
     * 
     * @return the HTTP status code
     */
    public int getStatusCode() {
        return statusCode;
    }
}