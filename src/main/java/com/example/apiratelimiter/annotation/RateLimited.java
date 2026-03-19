package com.example.apiratelimiter.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation for marking endpoints that require rate limiting.
 * 
 * This annotation can be applied to controller methods to enable
 * rate limiting with custom configuration options.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimited {
    
    /**
     * Custom error message to return when rate limit is exceeded.
     * 
     * @return the error message
     */
    String message() default "Too many requests. Please try again later.";
    
    /**
     * HTTP status code to return when rate limit is exceeded.
     * 
     * @return the HTTP status code
     */
    int statusCode() default 429;
    
    /**
     * Number of requests allowed per time window.
     * If not specified, uses the default from configuration.
     * 
     * @return the request limit
     */
    int requestsPerMinute() default -1;
}