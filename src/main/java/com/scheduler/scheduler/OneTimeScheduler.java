package com.scheduler.scheduler;

import com.scheduler.entity.Job;
import com.scheduler.enums.JobStatus;
import com.scheduler.enums.JobType;
import com.scheduler.repository.JobRepository;
import com.scheduler.service.LeaderElectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class OneTimeScheduler {

    private static final Logger log = LoggerFactory.getLogger(OneTimeScheduler.class);

    private final JobRepository jobRepository;
    private final JobDispatcher jobDispatcher;
    private final LeaderElectionService leaderElectionService;

    public OneTimeScheduler(JobRepository jobRepository,
                            JobDispatcher jobDispatcher,
                            LeaderElectionService leaderElectionService) {
        this.jobRepository = jobRepository;
        this.jobDispatcher = jobDispatcher;
        this.leaderElectionService = leaderElectionService;
    }

    @Scheduled(fixedDelayString = "${scheduler.polling.one-time-interval-ms:2000}")
    public void pollDueOneTimeAndRetryJobs() {
        if (!leaderElectionService.isLeader()) {
            return;
        }

        Instant now = Instant.now();

        List<Job> dueOneTime = jobRepository.findDueJobs(
                JobType.ONE_TIME,
                List.of(JobStatus.SCHEDULED, JobStatus.PENDING),
                now
        );
        for (Job job : dueOneTime) {
            try {
                jobDispatcher.dispatch(job);
            } catch (Exception e) {
                log.error("Failed to dispatch one-time job {}: {}", job.getId(), e.getMessage());
            }
        }

        List<Job> dueRetries = jobRepository.findDueRetries(now);
        for (Job job : dueRetries) {
            try {
                jobDispatcher.dispatch(job);
            } catch (Exception e) {
                log.error("Failed to dispatch retry job {}: {}", job.getId(), e.getMessage());
            }
        }
    }
}
