package io.github.krysteq.neobank.common.ratelimit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitProperties rateLimitProperties;

    private final RateLimitService rateLimitService;

    public RateLimitFilter(
            RateLimitProperties rateLimitProperties,
            RateLimitService rateLimitService
    ) {
        this.rateLimitProperties = rateLimitProperties;
        this.rateLimitService = rateLimitService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = String.valueOf(request.getRequestURL());
        String key = null;
        int limit = 0;

        if (path.equals("/api/auth/login") || path.equals("/api/auth/register")) {
            key = "auth:" + request.getRemoteAddr();
            limit = rateLimitProperties.authPerMinute();
        }
        else if (path.equals("/api/")) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            key = "api:" + authentication.getName();
            limit = rateLimitProperties.apiPerMinute();
        }

        if (key != null) {
            if (!rateLimitService.tryAcquire(key, limit)) {
                response.setStatus(429);
                response.setHeader("Retry-After", "60");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
