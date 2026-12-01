package com.hbg.psu.ms_padashboard.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_MS = 60_000;
    private static final int REGISTER_MAX = 5;
    private static final int PURPLEAIR_MAX = 60;
    private static final int MAX_TRACKED_KEYS = 10_000;

    private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
        throws ServletException, IOException {
        String path = req.getRequestURI();
        String bucket;
        int max;

        if ("POST".equals(req.getMethod()) && path.equals("/api/v1/sensors")) {
            bucket = "register";
            max = REGISTER_MAX;
        } else if (path.startsWith("/api/v1/purpleair/")) {
            bucket = "purpleair";
            max = PURPLEAIR_MAX;
        } else {
            chain.doFilter(req, res);
            return;
        }

        if (allow(bucket + ":" + req.getRemoteAddr(), max)) {
            chain.doFilter(req, res);
            return;
        }

        res.setStatus(429);
        res.setHeader("Retry-After", "60");
        res.setContentType("application/json");
        res.getOutputStream().write(
            "{\"message\":\"Too many requests. Please wait a minute and try again.\"}"
                .getBytes(StandardCharsets.UTF_8));
    }

    private boolean allow(String key, int max) {
        long now = System.currentTimeMillis();
        if (hits.size() > MAX_TRACKED_KEYS) hits.clear();

        Deque<Long> times = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (times) {
            while (!times.isEmpty() && now - times.peekFirst() > WINDOW_MS) times.pollFirst();
            if (times.size() >= max) return false;
            times.addLast(now);
            return true;
        }
    }
}
