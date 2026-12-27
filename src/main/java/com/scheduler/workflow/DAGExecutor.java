package com.scheduler.workflow;

import com.scheduler.entity.Job;
import com.scheduler.entity.Workflow;
import com.scheduler.enums.JobStatus;
import com.scheduler.repository.JobRepository;
import com.scheduler.repository.WorkflowRepository;
import com.scheduler.scheduler.JobDispatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DAGExecutor {

    private static final Logger log = LoggerFactory.getLogger(DAGExecutor.class);

    private final DependencyResolver dependencyResolver;
    private final JobDispatcher jobDispatcher;
    private final JobRepository jobRepository;
    private final WorkflowRepository workflowRepository;

    public DAGExecutor(DependencyResolver dependencyResolver,
                       JobDispatcher jobDispatcher,
                       JobRepository jobRepository,
                       WorkflowRepository workflowRepository) {
        this.dependencyResolver = dependencyResolver;
        this.jobDispatcher = jobDispatcher;
        this.jobRepository = jobRepository;
        this.workflowRepository = workflowRepository;
    }

    public void startWorkflow(Long workflowId) {
        Workflow workflow = workflowRepository.findById(workflowId).orElse(null);
        if (workflow != null) {
            workflow.setStatus("RUNNING");
            workflowRepository.save(workflow);
        }

        List<Job> readyJobs = dependencyResolver.findReadyJobs(workflowId);
        log.info("Starting workflow {} with {} root tasks", workflowId, readyJobs.size());
        for (Job job : readyJobs) {
            jobDispatcher.dispatch(job);
        }
    }

    public void onTaskCompleted(Long workflowId) {
        if (workflowId == null) {
            return;
        }

        List<Job> workflowJobs = jobRepository.findByWorkflowId(workflowId);
        boolean allCompleted = workflowJobs.stream().allMatch(j -> j.getStatus() == JobStatus.COMPLETED);
        if (allCompleted) {
            workflowRepository.findById(workflowId).ifPresent(wf -> {
                wf.setStatus("COMPLETED");
                workflowRepository.save(wf);
                log.info("Workflow {} completed all {} tasks", workflowId, workflowJobs.size());
            });
            return;
        }

        List<Job> readyJobs = dependencyResolver.findReadyJobs(workflowId);
        for (Job job : readyJobs) {
            jobDispatcher.dispatch(job);
        }
    }

    public void onTaskFailed(Long workflowId) {
        if (workflowId == null) {
            return;
        }
        workflowRepository.findById(workflowId).ifPresent(wf -> {
            wf.setStatus("FAILED");
            workflowRepository.save(wf);
            log.warn("Workflow {} marked FAILED due to task failure", workflowId);
        });
    }
}
