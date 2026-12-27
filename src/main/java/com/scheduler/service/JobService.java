package com.scheduler.service;

import com.scheduler.dto.CreateJobRequest;
import com.scheduler.dto.JobResponse;
import com.scheduler.dto.JobStatusResponse;
import com.scheduler.entity.Job;
import com.scheduler.entity.JobExecution;
import com.scheduler.enums.JobStatus;
import com.scheduler.enums.JobType;
import com.scheduler.exception.JobNotFoundException;
import com.scheduler.repository.JobExecutionRepository;
import com.scheduler.repository.JobRepository;
import com.scheduler.scheduler.CronScheduler;
import com.scheduler.scheduler.JobDispatcher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final JobExecutionRepository executionRepository;
    private final JobDispatcher jobDispatcher;
    private final CronScheduler cronScheduler;

    public JobService(JobRepository jobRepository,
                      JobExecutionRepository executionRepository,
                      JobDispatcher jobDispatcher,
                      CronScheduler cronScheduler) {
        this.jobRepository = jobRepository;
        this.executionRepository = executionRepository;
        this.jobDispatcher = jobDispatcher;
        this.cronScheduler = cronScheduler;
    }

    @Transactional
    public JobResponse createJob(CreateJobRequest request) {
        Job job = new Job();
        job.setName(request.getName());
        job.setType(request.getType());
        job.setPayload(request.getPayload());
        job.setCronExpression(request.getCronExpression());
        job.setMaxRetries(request.getMaxRetries() != null ? request.getMaxRetries() : 3);
        job.setTimeoutSeconds(request.getTimeoutSeconds() != null ? request.getTimeoutSeconds() : 300);
        job.setPriority(request.getPriority() != null ? request.getPriority() : 5);

        Instant now = Instant.now();
        if (request.getType() == JobType.CRON) {
            if (request.getCronExpression() == null || request.getCronExpression().isBlank()) {
                throw new IllegalArgumentException("cronExpression is required for CRON jobs");
            }
            job.setNextRunAt(cronScheduler.computeNextRun(request.getCronExpression(), now));
            job.setStatus(JobStatus.SCHEDULED);
        } else {
            Instant scheduledAt = request.getScheduledAt() != null ? request.getScheduledAt() : now;
            job.setScheduledAt(scheduledAt);
            job.setNextRunAt(scheduledAt);
            job.setStatus(JobStatus.SCHEDULED);
        }

        Job saved = jobRepository.save(job);
        return JobResponse.fromEntity(saved);
    }

    public JobResponse getJob(Long id) {
        Job job = jobRepository.findById(id).orElseThrow(() -> new JobNotFoundException(id));
        return JobResponse.fromEntity(job);
    }

    public List<JobResponse> getAllJobs() {
        return jobRepository.findAll().stream()
                .map(JobResponse::fromEntity)
                .toList();
    }

    public JobStatusResponse getJobStatus(Long id) {
        Job job = jobRepository.findById(id).orElseThrow(() -> new JobNotFoundException(id));
        Optional<JobExecution> latestExec = executionRepository.findTopByJobIdOrderByCreatedAtDesc(id);

        JobStatusResponse response = new JobStatusResponse();
        response.setJobId(job.getId());
        response.setName(job.getName());
        response.setStatus(job.getStatus());
        response.setRetryCount(job.getRetryCount());
        response.setMaxRetries(job.getMaxRetries());
        latestExec.ifPresent(exec -> {
            response.setLatestExecutionStatus(exec.getStatus());
            response.setWorkerNodeId(exec.getWorkerNodeId());
            response.setLastStartedAt(exec.getStartedAt());
            response.setLastFinishedAt(exec.getFinishedAt());
            response.setLastErrorMessage(exec.getErrorMessage());
        });
        return response;
    }

    @Transactional
    public JobResponse triggerJobNow(Long id) {
        Job job = jobRepository.findById(id).orElseThrow(() -> new JobNotFoundException(id));
        jobDispatcher.dispatch(job);
        return JobResponse.fromEntity(job);
    }

    @Transactional
    public JobResponse cancelJob(Long id) {
        Job job = jobRepository.findById(id).orElseThrow(() -> new JobNotFoundException(id));
        job.setStatus(JobStatus.CANCELLED);
        Job saved = jobRepository.save(job);
        return JobResponse.fromEntity(saved);
    }
}
