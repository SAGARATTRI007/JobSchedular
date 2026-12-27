package com.scheduler.scheduler;

import com.scheduler.entity.Job;
import com.scheduler.enums.JobStatus;
import com.scheduler.enums.JobType;
import com.scheduler.repository.JobRepository;
import com.scheduler.service.LeaderElectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

@Component
public class CronScheduler {

    private static final Logger log = LoggerFactory.getLogger(CronScheduler.class);

    private final JobRepository jobRepository;
    private final JobDispatcher jobDispatcher;
    private final LeaderElectionService leaderElectionService;

    public CronScheduler(JobRepository jobRepository,
                         JobDispatcher jobDispatcher,
                         LeaderElectionService leaderElectionService) {
        this.jobRepository = jobRepository;
        this.jobDispatcher = jobDispatcher;
        this.leaderElectionService = leaderElectionService;
    }

    @Scheduled(fixedDelayString = "${scheduler.polling.cron-interval-ms:5000}")
    public void pollDueCronJobs() {
        if (!leaderElectionService.isLeader()) {
            return;
        }

        Instant now = Instant.now();
        List<Job> dueJobs = jobRepository.findDueJobs(
                JobType.CRON,
                List.of(JobStatus.SCHEDULED, JobStatus.PENDING, JobStatus.COMPLETED),
                now
        );

        for (Job job : dueJobs) {
            try {
                Instant nextRun = computeNextRun(job.getCronExpression(), now);
                job.setNextRunAt(nextRun);
                jobDispatcher.dispatch(job);
            } catch (Exception e) {
                log.error("Failed to schedule cron job {}: {}", job.getId(), e.getMessage());
            }
        }
    }

    public Instant computeNextRun(String cronExpression, Instant from) {
        CronExpression cron = CronExpression.parse(cronExpression);
        ZonedDateTime next = cron.next(ZonedDateTime.ofInstant(from, ZoneId.systemDefault()));
        return next != null ? next.toInstant() : null;
    }
}
