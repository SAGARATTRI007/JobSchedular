package com.scheduler.dto;

import com.scheduler.enums.ExecutionStatus;
import com.scheduler.enums.JobStatus;

import java.time.Instant;

public class JobStatusResponse {

    private Long jobId;
    private String name;
    private JobStatus status;
    private ExecutionStatus latestExecutionStatus;
    private String workerNodeId;
    private Integer retryCount;
    private Integer maxRetries;
    private Instant lastStartedAt;
    private Instant lastFinishedAt;
    private String lastErrorMessage;

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public JobStatus getStatus() { return status; }
    public void setStatus(JobStatus status) { this.status = status; }
    public ExecutionStatus getLatestExecutionStatus() { return latestExecutionStatus; }
    public void setLatestExecutionStatus(ExecutionStatus latestExecutionStatus) { this.latestExecutionStatus = latestExecutionStatus; }
    public String getWorkerNodeId() { return workerNodeId; }
    public void setWorkerNodeId(String workerNodeId) { this.workerNodeId = workerNodeId; }
    public Integer getRetryCount() { return retryCount; }
    public void setRetryCount(Integer retryCount) { this.retryCount = retryCount; }
    public Integer getMaxRetries() { return maxRetries; }
    public void setMaxRetries(Integer maxRetries) { this.maxRetries = maxRetries; }
    public Instant getLastStartedAt() { return lastStartedAt; }
    public void setLastStartedAt(Instant lastStartedAt) { this.lastStartedAt = lastStartedAt; }
    public Instant getLastFinishedAt() { return lastFinishedAt; }
    public void setLastFinishedAt(Instant lastFinishedAt) { this.lastFinishedAt = lastFinishedAt; }
    public String getLastErrorMessage() { return lastErrorMessage; }
    public void setLastErrorMessage(String lastErrorMessage) { this.lastErrorMessage = lastErrorMessage; }
}
