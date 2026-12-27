package com.scheduler.worker;

import com.scheduler.entity.JobExecution;
import com.scheduler.service.JobExecutionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class JobWorker {

    private static final Logger log = LoggerFactory.getLogger(JobWorker.class);

    private final JobExecutionService executionService;
    private final WorkerManager workerManager;

    public JobWorker(JobExecutionService executionService, WorkerManager workerManager) {
        this.executionService = executionService;
        this.workerManager = workerManager;
    }

    public void execute(Long jobId, String jobName, String payload) {
        workerManager.incrementActiveTasks();
        JobExecution execution = executionService.startExecution(jobId, workerManager.getNodeId());
        try {
            log.info("Worker {} executing job {} ({}) with payload: {}",
                    workerManager.getNodeId(), jobId, jobName, payload);

            if (payload != null && payload.contains("FAIL_SIMULATION")) {
                throw new RuntimeException("Simulated job failure from payload");
            }

            // Simulate task processing
            Thread.sleep(100);

            String output = "Executed job '" + jobName + "' on worker " + workerManager.getNodeId();
            executionService.completeExecution(execution.getId(), output);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            executionService.failExecution(execution.getId(), "Job execution interrupted");
        } catch (Exception e) {
            log.error("Worker {} failed executing job {}: {}", workerManager.getNodeId(), jobId, e.getMessage());
            executionService.failExecution(execution.getId(), e.getMessage());
        } finally {
            workerManager.decrementActiveTasks();
        }
    }
}
