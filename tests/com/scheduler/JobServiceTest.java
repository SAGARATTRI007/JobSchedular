package com.scheduler;

import com.scheduler.dto.CreateJobRequest;
import com.scheduler.dto.JobResponse;
import com.scheduler.entity.Job;
import com.scheduler.enums.JobStatus;
import com.scheduler.enums.JobType;
import com.scheduler.exception.JobNotFoundException;
import com.scheduler.repository.JobExecutionRepository;
import com.scheduler.repository.JobRepository;
import com.scheduler.scheduler.CronScheduler;
import com.scheduler.scheduler.JobDispatcher;
import com.scheduler.service.JobService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private JobExecutionRepository executionRepository;

    @Mock
    private JobDispatcher jobDispatcher;

    @Mock
    private CronScheduler cronScheduler;

    private JobService jobService;

    @BeforeEach
    void setUp() {
        jobService = new JobService(jobRepository, executionRepository, jobDispatcher, cronScheduler);
    }

    @Test
    void createOneTimeJob_setsScheduledStatus() {
        CreateJobRequest request = new CreateJobRequest();
        request.setName("send-report");
        request.setType(JobType.ONE_TIME);
        request.setPayload("{\"report\":\"daily\"}");
        request.setScheduledAt(Instant.now().plusSeconds(60));

        when(jobRepository.save(any(Job.class))).thenAnswer(inv -> {
            Job j = inv.getArgument(0);
            j.setId(1L);
            return j;
        });

        JobResponse response = jobService.createJob(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("send-report", response.getName());
        assertEquals(JobStatus.SCHEDULED, response.getStatus());
        verify(jobRepository).save(any(Job.class));
    }

    @Test
    void createCronJob_withoutCronExpression_throwsException() {
        CreateJobRequest request = new CreateJobRequest();
        request.setName("invalid-cron");
        request.setType(JobType.CRON);

        assertThrows(IllegalArgumentException.class, () -> jobService.createJob(request));
    }

    @Test
    void getJob_whenNotFound_throwsJobNotFoundException() {
        when(jobRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(JobNotFoundException.class, () -> jobService.getJob(99L));
    }

    @Test
    void triggerJobNow_dispatchesToKafka() {
        Job job = new Job();
        job.setId(10L);
        job.setName("manual-job");
        job.setType(JobType.ONE_TIME);
        job.setStatus(JobStatus.SCHEDULED);

        when(jobRepository.findById(10L)).thenReturn(Optional.of(job));

        jobService.triggerJobNow(10L);

        verify(jobDispatcher).dispatch(job);
    }
}
