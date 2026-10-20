package com.engagepilot.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    // Allow 60 requests per minute per IP address
    private static final int MAX_REQUESTS_PER_MINUTE = 60;
    private static final long WINDOW_DURATION_MILLIS = 60_000L;

    private final Map<String, ClientRequestTracker> requestTrackers = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getRequestURI();

        // Apply rate limits specifically to sensitive API surfaces
        if (path.startsWith("/api/auth/") || path.startsWith("/api/copilot/") || path.startsWith("/api/webhooks/")) {
            String clientIp = resolveClientIp(request);
            long currentTime = Instant.now().toEpochMilli();

            ClientRequestTracker tracker = requestTrackers.compute(clientIp, (key, existingTracker) -> {
                if (existingTracker == null || (currentTime - existingTracker.windowStartTimestamp) > WINDOW_DURATION_MILLIS) {
                    return new ClientRequestTracker(currentTime, 1);
                }
                existingTracker.requestCount++;
                return existingTracker;
            });

            if (tracker.requestCount > MAX_REQUESTS_PER_MINUTE) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\": \"Too many requests. Please slow down and try again later.\"}");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private String resolveClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private static class ClientRequestTracker {
        private final long windowStartTimestamp;
        private int requestCount;

        public ClientRequestTracker(long windowStartTimestamp, int requestCount) {
            this.windowStartTimestamp = windowStartTimestamp;
            this.requestCount = requestCount;
        }
    }
}