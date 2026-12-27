package com.scheduler.service;

import com.scheduler.entity.JobExecution;
import com.scheduler.enums.ExecutionStatus;
import com.scheduler.repository.JobExecutionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class JobRecoveryService {

    private static final Logger log = LoggerFactory.getLogger(JobRecoveryService.class);

    private final JobExecutionRepository executionRepository;
    private final JobExecutionService jobExecutionService;
    private final LeaderElectionService leaderElectionService;
    private final long staleExecutionSeconds;

    public JobRecoveryService(
            JobExecutionRepository executionRepository,
            JobExecutionService jobExecutionService,
            LeaderElectionService leaderElectionService,
            @Value("${scheduler.polling.stale-execution-seconds:120}") long staleExecutionSeconds) {
        this.executionRepository = executionRepository;
        this.jobExecutionService = jobExecutionService;
        this.leaderElectionService = leaderElectionService;
        this.staleExecutionSeconds = staleExecutionSeconds;
    }

    @Scheduled(fixedDelayString = "${scheduler.polling.recovery-interval-ms:30000}")
    public void recoverStaleExecutions() {
        if (!leaderElectionService.isLeader()) {
            return;
        }

        Instant cutoff = Instant.now().minusSeconds(staleExecutionSeconds);
        List<JobExecution> staleExecutions = executionRepository.findStaleExecutions(ExecutionStatus.RUNNING, cutoff);

        for (JobExecution execution : staleExecutions) {
            log.warn("Recovering stale execution {} for job {} (worker={})",
                    execution.getId(), execution.getJobId(), execution.getWorkerNodeId());
            jobExecutionService.failExecution(
                    execution.getId(),
                    "Execution timed out or worker node crashed (stale > " + staleExecutionSeconds + "s)"
            );
        }
    }
}
