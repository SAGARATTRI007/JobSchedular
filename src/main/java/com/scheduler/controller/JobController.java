package com.scheduler.controller;

import com.scheduler.dto.CreateJobRequest;
import com.scheduler.dto.JobResponse;
import com.scheduler.dto.JobStatusResponse;
import com.scheduler.entity.JobExecution;
import com.scheduler.service.JobExecutionService;
import com.scheduler.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")
public class JobController {

    private final JobService jobService;
    private final JobExecutionService executionService;

    public JobController(JobService jobService, JobExecutionService executionService) {
        this.jobService = jobService;
        this.executionService = executionService;
    }

    @PostMapping
    public ResponseEntity<JobResponse> createJob(@Valid @RequestBody CreateJobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.createJob(request));
    }

    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJob(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJob(id));
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<JobStatusResponse> getJobStatus(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobStatus(id));
    }

    @GetMapping("/{id}/executions")
    public ResponseEntity<List<JobExecution>> getJobExecutions(@PathVariable Long id) {
        return ResponseEntity.ok(executionService.getExecutionsForJob(id));
    }

    @PostMapping("/{id}/trigger")
    public ResponseEntity<JobResponse> triggerJob(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.triggerJobNow(id));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<JobResponse> cancelJob(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.cancelJob(id));
    }
}
