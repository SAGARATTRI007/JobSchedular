package com.scheduler.service;

import com.scheduler.coordination.LeaderElector;
import jakarta.annotation.PreDestroy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class LeaderElectionService {

    private final LeaderElector leaderElector;

    public LeaderElectionService(LeaderElector leaderElector) {
        this.leaderElector = leaderElector;
    }

    @Scheduled(fixedDelayString = "${scheduler.leader.heartbeat-interval-ms:5000}")
    public void maintainLeadership() {
        leaderElector.tryAcquireOrRenew();
    }

    public boolean isLeader() {
        return leaderElector.isLeader();
    }

    public String getCurrentLeaderId() {
        return leaderElector.getCurrentLeaderId();
    }

    public String getNodeId() {
        return leaderElector.getNodeId();
    }

    @PreDestroy
    public void shutdown() {
        leaderElector.stepDown();
    }
}
