package com.demo.governance;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

@Component
public class GovernanceSecurityFilter extends OncePerRequestFilter {
    @Value("${governance.security.api-key:}") private String apiKey;
    @Value("${governance.security.enforce:false}") private boolean enforce;

    @Override protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "no-referrer");
        response.setHeader("Content-Security-Policy", "default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; connect-src 'self'; object-src 'none'; frame-ancestors 'none'");
        String correlation = UUID.randomUUID().toString();
        response.setHeader("X-Request-ID", correlation);
        String path = request.getRequestURI();
        boolean protectedRoute = path.startsWith("/api/") && !path.equals("/api/health");
        if (enforce && protectedRoute) {
            if (apiKey == null || apiKey.isBlank()) {
                response.sendError(503, "Governance API key not configured"); return;
            }
            String provided = request.getHeader("X-API-Key");
            if (provided == null || !MessageDigest.isEqual(apiKey.getBytes(StandardCharsets.UTF_8), provided.getBytes(StandardCharsets.UTF_8))) {
                response.sendError(401, "Unauthorized"); return;
            }
        }
        chain.doFilter(request, response);
    }
}