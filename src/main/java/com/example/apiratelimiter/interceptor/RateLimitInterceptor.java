package com.example.apiratelimiter.interceptor;

import java.lang.reflect.Method;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.apiratelimiter.annotation.RateLimited;
import com.example.apiratelimiter.exception.RateLimitExceededException;
import com.example.apiratelimiter.service.RateLimiterService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Component
public class RateLimitInterceptor implements HandlerInterceptor {
    
    @Autowired
    private RateLimiterService rateLimiterService;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, 
                           Object handler) throws Exception {
        
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        
        // Check if the method is annotated with @RateLimited
        RateLimited rateLimited = method.getAnnotation(RateLimited.class);
        
        if (rateLimited != null) {
            String clientIp = getClientIpAddress(request);
            
            if (!rateLimiterService.isRequestAllowed(clientIp)) {
                throw new RateLimitExceededException(rateLimited.message(), rateLimited.statusCode());
            }
        }
        
        return true;
    }
    
    /**
     * Extract client IP address from request
     * @param request The HTTP request
     * @return Client IP address
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            // If there are multiple IPs in X-Forwarded-For, take the first one
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}