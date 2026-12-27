package com.scheduler.service;

import com.scheduler.entity.Job;
import com.scheduler.enums.JobStatus;
import com.scheduler.monitoring.MetricsService;
import com.scheduler.repository.JobRepository;
import com.scheduler.retry.BackoffCalculator;
import com.scheduler.retry.DeadLetterHandler;
import com.scheduler.retry.RetryPolicy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class RetryService {

    private static final Logger log = LoggerFactory.getLogger(RetryService.class);

    private final RetryPolicy retryPolicy;
    private final BackoffCalculator backoffCalculator;
    private final DeadLetterHandler deadLetterHandler;
    private final JobRepository jobRepository;
    private final MetricsService metricsService;

    public RetryService(RetryPolicy retryPolicy,
                        BackoffCalculator backoffCalculator,
                        DeadLetterHandler deadLetterHandler,
                        JobRepository jobRepository,
                        MetricsService metricsService) {
        this.retryPolicy = retryPolicy;
        this.backoffCalculator = backoffCalculator;
        this.deadLetterHandler = deadLetterHandler;
        this.jobRepository = jobRepository;
        this.metricsService = metricsService;
    }

    public boolean handleFailure(Job job, String errorMessage) {
        if (retryPolicy.shouldRetry(job)) {
            int nextAttempt = (job.getRetryCount() != null ? job.getRetryCount() : 0) + 1;
            long delayMs = backoffCalculator.calculateDelayMs(nextAttempt);

            job.setRetryCount(nextAttempt);
            job.setStatus(JobStatus.RETRYING);
            job.setNextRunAt(Instant.now().plusMillis(delayMs));
            jobRepository.save(job);

            metricsService.recordJobRetried();
            log.info("Scheduled retry #{} for job {} in {} ms", nextAttempt, job.getId(), delayMs);
            return true;
        } else {
            deadLetterHandler.sendToDeadLetter(job, errorMessage);
            return false;
        }
    }
}
