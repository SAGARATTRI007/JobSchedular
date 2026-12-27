package com.scheduler.controller;

import com.scheduler.entity.WorkerNode;
import com.scheduler.monitoring.HealthCheckService;
import com.scheduler.monitoring.MetricsService;
import com.scheduler.service.SchedulerService;
import com.scheduler.worker.WorkerManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final MetricsService metricsService;
    private final HealthCheckService healthCheckService;
    private final SchedulerService schedulerService;
    private final WorkerManager workerManager;

    public DashboardController(MetricsService metricsService,
                               HealthCheckService healthCheckService,
                               SchedulerService schedulerService,
                               WorkerManager workerManager) {
        this.metricsService = metricsService;
        this.healthCheckService = healthCheckService;
        this.schedulerService = schedulerService;
        this.workerManager = workerManager;
    }

    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverview() {
        Map<String, Object> overview = new HashMap<>();
        overview.put("metrics", metricsService.getSummaryMetrics());
        overview.put("cluster", schedulerService.getClusterStatus());
        overview.put("health", healthCheckService.checkHealth());
        overview.put("workers", workerManager.getActiveWorkers());
        return ResponseEntity.ok(overview);
    }

    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getMetrics() {
        return ResponseEntity.ok(metricsService.getSummaryMetrics());
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getHealth() {
        return ResponseEntity.ok(healthCheckService.checkHealth());
    }

    @GetMapping("/workers")
    public ResponseEntity<List<WorkerNode>> getWorkers() {
        return ResponseEntity.ok(workerManager.getActiveWorkers());
    }

    @PostMapping("/poll")
    public ResponseEntity<Map<String, String>> triggerPoll() {
        schedulerService.triggerPollCycle();
        return ResponseEntity.ok(Map.of("status", "poll triggered"));
    }
}
