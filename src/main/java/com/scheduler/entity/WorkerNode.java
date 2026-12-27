package com.scheduler.entity;

import java.time.Instant;

public class WorkerNode {

    private String nodeId;
    private String host;
    private String status;
    private int activeTasks;
    private Instant lastHeartbeat;

    public WorkerNode() {
    }

    public WorkerNode(String nodeId, String host, String status, int activeTasks, Instant lastHeartbeat) {
        this.nodeId = nodeId;
        this.host = host;
        this.status = status;
        this.activeTasks = activeTasks;
        this.lastHeartbeat = lastHeartbeat;
    }

    public String getNodeId() { return nodeId; }
    public void setNodeId(String nodeId) { this.nodeId = nodeId; }
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getActiveTasks() { return activeTasks; }
    public void setActiveTasks(int activeTasks) { this.activeTasks = activeTasks; }
    public Instant getLastHeartbeat() { return lastHeartbeat; }
    public void setLastHeartbeat(Instant lastHeartbeat) { this.lastHeartbeat = lastHeartbeat; }
}
