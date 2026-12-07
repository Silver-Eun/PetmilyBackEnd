package com.petmily.service;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Component
public class PasswordResetRateLimiter {
    private static final long WINDOW_MILLIS = 15 * 60 * 1000L;
    private static final int MAX_REQUESTS_PER_WINDOW = 5;
    private static final int MAX_TRACKED_ACCOUNTS = 8192;

    private final Map<String, Window> windows = new LinkedHashMap<>(128, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Window> eldest) {
            return size() > MAX_TRACKED_ACCOUNTS;
        }
    };

    public synchronized boolean allow(String userId, String remoteAddress) {
        if (userId == null || userId.isBlank() || remoteAddress == null || remoteAddress.isBlank()) return false;
        long now = System.currentTimeMillis();
        return increment("account:" + userId.trim().toLowerCase(Locale.ROOT), now)
                && increment("address:" + remoteAddress.trim(), now);
    }

    private boolean increment(String key, long now) {
        Window window = windows.get(key);
        if (window == null || now - window.startedAt >= WINDOW_MILLIS) {
            windows.put(key, new Window(now, 1));
            return true;
        }
        if (window.count >= MAX_REQUESTS_PER_WINDOW) return false;
        window.count++;
        return true;
    }

    private static final class Window {
        private final long startedAt;
        private int count;

        private Window(long startedAt, int count) {
            this.startedAt = startedAt;
            this.count = count;
        }
    }
}
