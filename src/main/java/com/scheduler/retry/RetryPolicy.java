package com.scheduler.retry;

import com.scheduler.entity.Job;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RetryPolicy {

    private final int defaultMaxRetries;

    public RetryPolicy(@Value("${scheduler.retry.default-max-retries:3}") int defaultMaxRetries) {
        this.defaultMaxRetries = defaultMaxRetries;
    }

    public boolean shouldRetry(Job job) {
        int maxRetries = job.getMaxRetries() != null ? job.getMaxRetries() : defaultMaxRetries;
        int currentRetries = job.getRetryCount() != null ? job.getRetryCount() : 0;
        return currentRetries < maxRetries;
    }

    public int getDefaultMaxRetries() {
        return defaultMaxRetries;
    }
}
