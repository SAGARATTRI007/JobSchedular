package com.scheduler.coordination;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class LeaderElector {

    private static final Logger log = LoggerFactory.getLogger(LeaderElector.class);

    private final DistributedLock distributedLock;
    private final String lockKey;
    private final String nodeId;
    private final Duration leaseDuration;
    private final AtomicBoolean leader = new AtomicBoolean(false);

    public LeaderElector(
            DistributedLock distributedLock,
            @Value("${scheduler.leader.lock-key:scheduler:leader:lock}") String lockKey,
            @Value("${scheduler.node-id:node-1}") String nodeId,
            @Value("${scheduler.leader.lease-seconds:15}") long leaseSeconds) {
        this.distributedLock = distributedLock;
        this.lockKey = lockKey;
        this.nodeId = nodeId;
        this.leaseDuration = Duration.ofSeconds(leaseSeconds);
    }

    public boolean tryAcquireOrRenew() {
        if (leader.get()) {
            boolean renewed = distributedLock.renewLock(lockKey, nodeId, leaseDuration);
            if (!renewed) {
                log.warn("Node {} lost leader lease", nodeId);
                leader.set(false);
            }
            return renewed;
        }

        boolean acquired = distributedLock.tryLock(lockKey, nodeId, leaseDuration);
        if (acquired) {
            log.info("Node {} elected as leader", nodeId);
            leader.set(true);
        }
        return acquired;
    }

    public void stepDown() {
        if (leader.compareAndSet(true, false)) {
            distributedLock.releaseLock(lockKey, nodeId);
            log.info("Node {} stepped down from leadership", nodeId);
        }
    }

    public boolean isLeader() {
        return leader.get();
    }

    public String getCurrentLeaderId() {
        return distributedLock.getOwner(lockKey);
    }

    public String getNodeId() {
        return nodeId;
    }
}
