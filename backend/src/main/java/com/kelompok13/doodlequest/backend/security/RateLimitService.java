package com.kelompok13.doodlequest.backend.security;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@Service
public class RateLimitService {

    private static final long WINDOW_MS = 60_000;
    private static final int MAX_BUCKETS = 10_000;

    private final Map<String, RequestBucket> buckets = new HashMap<>();

    private long lastCleanup = 0;

    private static class RequestBucket {
        private final long startTime;
        private int count;

        private RequestBucket(long startTime) {
            this.startTime = startTime;
            this.count = 0;
        }
    }

    public synchronized void checkLimit(String key, int maxRequests) {

        long now = System.currentTimeMillis();

        if (now - lastCleanup >= WINDOW_MS) {
            buckets.entrySet().removeIf(entry ->
                    now - entry.getValue().startTime >= WINDOW_MS);
            lastCleanup = now;
        }

        RequestBucket bucket = buckets.get(key);

        if (bucket == null ||
                now - bucket.startTime >= WINDOW_MS) {

            if (bucket == null && buckets.size() >= MAX_BUCKETS) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Server sedang sibuk. Coba lagi nanti"
                );
            }

            bucket = new RequestBucket(now);
            buckets.put(key, bucket);
        }

        if (bucket.count >= maxRequests) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Terlalu banyak request. Coba lagi nanti"
            );
        }

        bucket.count++;
    }
}