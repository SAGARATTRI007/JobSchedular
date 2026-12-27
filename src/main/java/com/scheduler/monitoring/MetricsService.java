package com.scheduler.monitoring;

import com.scheduler.enums.JobStatus;
import com.scheduler.repository.JobExecutionRepository;
import com.scheduler.repository.JobRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class MetricsService {

    private final Counter jobsDispatchedCounter;
    private final Counter jobsCompletedCounter;
    private final Counter jobsFailedCounter;
    private final Counter jobsRetriedCounter;
    private final JobRepository jobRepository;
    private final JobExecutionRepository executionRepository;

    public MetricsService(MeterRegistry meterRegistry,
                          JobRepository jobRepository,
                          JobExecutionRepository executionRepository) {
        this.jobRepository = jobRepository;
        this.executionRepository = executionRepository;
        this.jobsDispatchedCounter = Counter.builder("scheduler.jobs.dispatched")
                .description("Total jobs dispatched to Kafka")
                .register(meterRegistry);
        this.jobsCompletedCounter = Counter.builder("scheduler.jobs.completed")
                .description("Total jobs completed successfully")
                .register(meterRegistry);
        this.jobsFailedCounter = Counter.builder("scheduler.jobs.failed")
                .description("Total job execution failures")
                .register(meterRegistry);
        this.jobsRetriedCounter = Counter.builder("scheduler.jobs.retried")
                .description("Total job retries scheduled")
                .register(meterRegistry);
    }

    public void recordJobDispatched() {
        jobsDispatchedCounter.increment();
    }

    public void recordJobCompleted() {
        jobsCompletedCounter.increment();
    }

    public void recordJobFailed() {
        jobsFailedCounter.increment();
    }

    public void recordJobRetried() {
        jobsRetriedCounter.increment();
    }

    public Map<String, Object> getSummaryMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalJobs", jobRepository.count());
        metrics.put("pendingJobs", jobRepository.countByStatus(JobStatus.PENDING));
        metrics.put("scheduledJobs", jobRepository.countByStatus(JobStatus.SCHEDULED));
        metrics.put("queuedJobs", jobRepository.countByStatus(JobStatus.QUEUED));
        metrics.put("runningJobs", jobRepository.countByStatus(JobStatus.RUNNING));
        metrics.put("completedJobs", jobRepository.countByStatus(JobStatus.COMPLETED));
        metrics.put("failedJobs", jobRepository.countByStatus(JobStatus.FAILED));
        metrics.put("retryingJobs", jobRepository.countByStatus(JobStatus.RETRYING));
        metrics.put("deadLetterJobs", jobRepository.countByStatus(JobStatus.DEAD_LETTER));
        metrics.put("totalExecutions", executionRepository.count());
        return metrics;
    }
}
