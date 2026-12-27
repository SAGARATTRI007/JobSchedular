package com.scheduler.retry;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class BackoffCalculator {

    private final long initialBackoffMs;
    private final double multiplier;
    private final long maxBackoffMs;

    public BackoffCalculator(
            @Value("${scheduler.retry.initial-backoff-ms:2000}") long initialBackoffMs,
            @Value("${scheduler.retry.backoff-multiplier:2.0}") double multiplier,
            @Value("${scheduler.retry.max-backoff-ms:60000}") long maxBackoffMs) {
        this.initialBackoffMs = initialBackoffMs;
        this.multiplier = multiplier;
        this.maxBackoffMs = maxBackoffMs;
    }

    public long calculateDelayMs(int retryAttempt) {
        if (retryAttempt <= 0) {
            return initialBackoffMs;
        }
        double delay = initialBackoffMs * Math.pow(multiplier, retryAttempt - 1);
        return Math.min((long) delay, maxBackoffMs);
    }
}
