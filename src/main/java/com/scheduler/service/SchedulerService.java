package com.scheduler.service;

import com.scheduler.scheduler.CronScheduler;
import com.scheduler.scheduler.OneTimeScheduler;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class SchedulerService {

    private final LeaderElectionService leaderElectionService;
    private final CronScheduler cronScheduler;
    private final OneTimeScheduler oneTimeScheduler;

    public SchedulerService(LeaderElectionService leaderElectionService,
                            CronScheduler cronScheduler,
                            OneTimeScheduler oneTimeScheduler) {
        this.leaderElectionService = leaderElectionService;
        this.cronScheduler = cronScheduler;
        this.oneTimeScheduler = oneTimeScheduler;
    }

    public Map<String, Object> getClusterStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("nodeId", leaderElectionService.getNodeId());
        status.put("isLeader", leaderElectionService.isLeader());
        status.put("currentLeaderId", leaderElectionService.getCurrentLeaderId());
        return status;
    }

    public void triggerPollCycle() {
        cronScheduler.pollDueCronJobs();
        oneTimeScheduler.pollDueOneTimeAndRetryJobs();
    }
}
