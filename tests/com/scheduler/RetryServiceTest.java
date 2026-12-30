package com.scheduler;

import com.scheduler.entity.Job;
import com.scheduler.enums.JobStatus;
import com.scheduler.monitoring.MetricsService;
import com.scheduler.repository.JobRepository;
import com.scheduler.retry.BackoffCalculator;
import com.scheduler.retry.DeadLetterHandler;
import com.scheduler.retry.RetryPolicy;
import com.scheduler.service.RetryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RetryServiceTest {

    @Mock
    private DeadLetterHandler deadLetterHandler;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private MetricsService metricsService;

    private RetryService retryService;

    @BeforeEach
    void setUp() {
        RetryPolicy retryPolicy = new RetryPolicy(3);
        BackoffCalculator backoffCalculator = new BackoffCalculator(1000, 2.0, 30000);
        retryService = new RetryService(retryPolicy, backoffCalculator, deadLetterHandler, jobRepository, metricsService);
    }

    @Test
    void handleFailure_whenRetriesRemaining_schedulesRetryWithBackoff() {
        Job job = new Job();
        job.setId(1L);
        job.setRetryCount(0);
        job.setMaxRetries(3);

        boolean willRetry = retryService.handleFailure(job, "Temporary error");

        assertTrue(willRetry);
        assertEquals(1, job.getRetryCount());
        assertEquals(JobStatus.RETRYING, job.getStatus());
        assertNotNull(job.getNextRunAt());
        verify(jobRepository).save(job);
        verify(metricsService).recordJobRetried();
        verifyNoInteractions(deadLetterHandler);
    }

    @Test
    void handleFailure_whenRetriesExhausted_sendsToDeadLetterQueue() {
        Job job = new Job();
        job.setId(2L);
        job.setRetryCount(3);
        job.setMaxRetries(3);

        boolean willRetry = retryService.handleFailure(job, "Fatal error");

        assertFalse(willRetry);
        verify(deadLetterHandler).sendToDeadLetter(job, "Fatal error");
    }
}
