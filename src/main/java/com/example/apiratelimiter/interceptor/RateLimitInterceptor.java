package com.example.apiratelimiter.interceptor;

import com.example.apiratelimiter.annotation.RateLimited;
import com.example.apiratelimiter.exception.RateLimitExceededException;
import com.example.apiratelimiter.service.RateLimiterService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor for implementing rate limiting on controller methods.
 * 
 * This interceptor checks for the @RateLimited annotation and applies
 * rate limiting logic before allowing requests to proceed.
 */
@Component
@Slf4j
public class RateLimitInterceptor implements HandlerInterceptor {
    
    @Autowired
    private RateLimiterService rateLimiterService;
    
    /**
     * Pre-handle method that checks rate limits before processing the request.
     * 
     * @param request the HTTP request
     * @param response the HTTP response
     * @param handler the handler method
     * @return true if the request should proceed, false otherwise
     * @throws Exception if an error occurs
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RateLimited rateLimited = handlerMethod.getMethodAnnotation(RateLimited.class);
        
        // If no @RateLimited annotation, allow the request
        if (rateLimited == null) {
            return true;
        }
        
        String ipAddress = getClientIpAddress(request);
        int requestsPerMinute = rateLimited.requestsPerMinute();
        String message = rateLimited.message();
        int statusCode = rateLimited.statusCode();
        
        log.debug("Checking rate limit for IP: {}, requests per minute: {}", ipAddress, requestsPerMinute);
        
        if (!rateLimiterService.isRequestAllowed(ipAddress, requestsPerMinute)) {
            throw new RateLimitExceededException(message, statusCode);
        }
        
        return true;
    }
    
    /**
     * Extracts the client IP address from the HTTP request.
     * 
     * @param request the HTTP request
     * @return the client IP address
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            // If there are multiple IPs (comma-separated), take the first one
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}