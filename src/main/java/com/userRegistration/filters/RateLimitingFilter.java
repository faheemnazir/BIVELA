package com.userRegistration.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitingFilter implements Filter {

    private final ConcurrentHashMap<String, RequestInfo> requestCounts = new ConcurrentHashMap<>();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String ip = httpRequest.getRemoteAddr();
        String path = httpRequest.getRequestURI();
        String method = httpRequest.getMethod();
        
        String key = ip + ":" + path;
        
        long now = System.currentTimeMillis();
        
        // Simple rate limiting logic
        if (path.startsWith("/api/auth/login") && "POST".equalsIgnoreCase(method)) {
            if (isRateLimited(key, 10, 60000, now)) { // 10 req/min
                httpResponse.setStatus(429);
                httpResponse.getWriter().write("Too Many Requests for login");
                return;
            }
        } else if (path.startsWith("/api/auth/forgot-password") && "POST".equalsIgnoreCase(method)) {
            if (isRateLimited(key, 3, 900000, now)) { // 3 req/15min
                httpResponse.setStatus(429);
                httpResponse.getWriter().write("Too Many Requests for forgot password");
                return;
            }
        } else if ("GET".equalsIgnoreCase(method)) {
            if (isRateLimited(key, 100, 60000, now)) { // 100 req/min for public GET
                httpResponse.setStatus(429);
                httpResponse.getWriter().write("Too Many Requests");
                return;
            }
        }
        
        chain.doFilter(request, response);
    }
    
    private boolean isRateLimited(String key, int maxRequests, long timeWindowMs, long now) {
        RequestInfo info = requestCounts.computeIfAbsent(key, k -> new RequestInfo(now));
        
        if (now - info.startTime > timeWindowMs) {
            info.startTime = now;
            info.count.set(1);
            return false;
        }
        
        return info.count.incrementAndGet() > maxRequests;
    }
    
    private static class RequestInfo {
        long startTime;
        AtomicInteger count = new AtomicInteger(0);
        
        RequestInfo(long startTime) {
            this.startTime = startTime;
        }
    }
}
