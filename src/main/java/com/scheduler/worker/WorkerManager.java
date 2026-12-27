package com.scheduler.worker;

import com.scheduler.coordination.LeaseManager;
import com.scheduler.entity.WorkerNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class WorkerManager {

    private final LeaseManager leaseManager;
    private final String nodeId;
    private final AtomicInteger activeTasks = new AtomicInteger(0);

    public WorkerManager(LeaseManager leaseManager,
                         @Value("${scheduler.node-id:node-1}") String nodeId) {
        this.leaseManager = leaseManager;
        this.nodeId = nodeId;
    }

    @Scheduled(fixedDelay = 5000)
    public void sendHeartbeat() {
        String host = resolveHost();
        String metadata = host + "|active=" + activeTasks.get() + "|ts=" + Instant.now().toEpochMilli();
        leaseManager.registerHeartbeat(nodeId, metadata, Duration.ofSeconds(15));
    }

    public void incrementActiveTasks() {
        activeTasks.incrementAndGet();
    }

    public void decrementActiveTasks() {
        activeTasks.decrementAndGet();
    }

    public int getActiveTasks() {
        return activeTasks.get();
    }

    public String getNodeId() {
        return nodeId;
    }

    public List<WorkerNode> getActiveWorkers() {
        Set<String> keys = leaseManager.getActiveWorkerKeys();
        List<WorkerNode> nodes = new ArrayList<>();
        for (String key : keys) {
            String workerId = key.replace("scheduler:worker:", "");
            nodes.add(new WorkerNode(workerId, resolveHost(), "ACTIVE",
                    workerId.equals(nodeId) ? activeTasks.get() : 0, Instant.now()));
        }
        return nodes;
    }

    private String resolveHost() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "localhost";
        }
    }
}
