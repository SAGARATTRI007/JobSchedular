package com.scheduler.service;

import com.scheduler.entity.Job;
import com.scheduler.entity.JobExecution;
import com.scheduler.enums.ExecutionStatus;
import com.scheduler.enums.JobStatus;
import com.scheduler.enums.JobType;
import com.scheduler.exception.JobNotFoundException;
import com.scheduler.monitoring.MetricsService;
import com.scheduler.repository.JobExecutionRepository;
import com.scheduler.repository.JobRepository;
import com.scheduler.workflow.DAGExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class JobExecutionService {

    private static final Logger log = LoggerFactory.getLogger(JobExecutionService.class);

    private final JobRepository jobRepository;
    private final JobExecutionRepository executionRepository;
    private final RetryService retryService;
    private final DAGExecutor dagExecutor;
    private final MetricsService metricsService;

    public JobExecutionService(JobRepository jobRepository,
                               JobExecutionRepository executionRepository,
                               RetryService retryService,
                               DAGExecutor dagExecutor,
                               MetricsService metricsService) {
        this.jobRepository = jobRepository;
        this.executionRepository = executionRepository;
        this.retryService = retryService;
        this.dagExecutor = dagExecutor;
        this.metricsService = metricsService;
    }

    @Transactional
    public JobExecution startExecution(Long jobId, String workerNodeId) {
        Job job = jobRepository.findById(jobId).orElseThrow(() -> new JobNotFoundException(jobId));
        job.setStatus(JobStatus.RUNNING);
        jobRepository.save(job);

        JobExecution execution = new JobExecution();
        execution.setJobId(jobId);
        execution.setStatus(ExecutionStatus.RUNNING);
        execution.setWorkerNodeId(workerNodeId);
        execution.setAttemptNumber((job.getRetryCount() != null ? job.getRetryCount() : 0) + 1);
        execution.setStartedAt(Instant.now());
        return executionRepository.save(execution);
    }

    @Transactional
    public void completeExecution(Long executionId, String output) {
        JobExecution execution = executionRepository.findById(executionId)
                .orElseThrow(() -> new IllegalArgumentException("Execution not found: " + executionId));
        execution.setStatus(ExecutionStatus.SUCCESS);
        execution.setFinishedAt(Instant.now());
        execution.setOutput(output);
        executionRepository.save(execution);

        Job job = jobRepository.findById(execution.getJobId())
                .orElseThrow(() -> new JobNotFoundException(execution.getJobId()));

        if (job.getType() == JobType.CRON) {
            job.setStatus(JobStatus.SCHEDULED);
        } else {
            job.setStatus(JobStatus.COMPLETED);
        }
        jobRepository.save(job);
        metricsService.recordJobCompleted();
        log.info("Job {} execution {} completed successfully", job.getId(), executionId);

        if (job.getWorkflowId() != null) {
            dagExecutor.onTaskCompleted(job.getWorkflowId());
        }
    }

    @Transactional
    public void failExecution(Long executionId, String errorMessage) {
        JobExecution execution = executionRepository.findById(executionId)
                .orElseThrow(() -> new IllegalArgumentException("Execution not found: " + executionId));
        execution.setStatus(ExecutionStatus.FAILED);
        execution.setFinishedAt(Instant.now());
        execution.setErrorMessage(errorMessage);
        executionRepository.save(execution);

        Job job = jobRepository.findById(execution.getJobId())
                .orElseThrow(() -> new JobNotFoundException(execution.getJobId()));

        metricsService.recordJobFailed();
        boolean willRetry = retryService.handleFailure(job, errorMessage);
        if (!willRetry && job.getWorkflowId() != null) {
            dagExecutor.onTaskFailed(job.getWorkflowId());
        }
    }

    public List<JobExecution> getExecutionsForJob(Long jobId) {
        return executionRepository.findByJobIdOrderByCreatedAtDesc(jobId);
    }
}
