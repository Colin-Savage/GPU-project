package com.neueda.leap.src.Security;

import java.io.IOException;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Logs request metadata only; request bodies, headers, query values, and identity claims are intentionally excluded. */
public class ApiRequestLoggingFilter extends OncePerRequestFilter {
    private static final Logger logger = LoggerFactory.getLogger(ApiRequestLoggingFilter.class);
    private static final Pattern EMAIL = Pattern.compile("(?i)^[^/@]+@[^/@]+\\.[^/@]+$");
    private static final Pattern NUMERIC_ID = Pattern.compile("^\\d+$");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long startedAt = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String actor = authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())
                    ? "anonymous" : "authenticated";
            logger.info("http_request method={} path={} status={} durationMs={} actor={}",
                    request.getMethod(), safeRoute(request.getRequestURI()), response.getStatus(), durationMs, actor);
        }
    }

    private String safeRoute(String uri) {
        String[] segments = uri.split("/");
        StringBuilder safe = new StringBuilder();
        for (String segment : segments) {
            if (segment.isEmpty()) continue;
            safe.append('/');
            if (EMAIL.matcher(segment).matches() || NUMERIC_ID.matcher(segment).matches()) {
                safe.append("{id}");
            } else {
                safe.append(segment.replaceAll("[^A-Za-z0-9._~-]", "_"));
            }
        }
        return safe.length() == 0 ? "/" : safe.toString();
    }
}
