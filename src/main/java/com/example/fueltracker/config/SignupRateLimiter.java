package com.example.fueltracker.config;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.TimeUnit;

@Component
public class SignupRateLimiter {
    private final ConcurrentHashMap<String, Deque<Long>> buckets = new ConcurrentHashMap<>();

    // limit and window can be made configurable
    private final int limit = 5;
    private final long windowMillis = TimeUnit.HOURS.toMillis(1);

    public boolean tryConsume(String key) {
        long now = Instant.now().toEpochMilli();
        Deque<Long> deque = buckets.computeIfAbsent(key, k -> new ConcurrentLinkedDeque<>());

        synchronized (deque) {
            // drop expired entries
            while (!deque.isEmpty() && (now - deque.peekFirst()) > windowMillis) {
                deque.removeFirst();
            }
            if (deque.size() >= limit) {
                return false;
            }
            deque.addLast(now);
            return true;
        }
    }
}
