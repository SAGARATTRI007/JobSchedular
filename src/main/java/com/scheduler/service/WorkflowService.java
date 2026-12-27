package com.scheduler.service;

import com.scheduler.dto.WorkflowRequest;
import com.scheduler.entity.Job;
import com.scheduler.entity.JobDependency;
import com.scheduler.entity.Workflow;
import com.scheduler.enums.JobStatus;
import com.scheduler.enums.JobType;
import com.scheduler.exception.WorkflowException;
import com.scheduler.repository.DependencyRepository;
import com.scheduler.repository.JobRepository;
import com.scheduler.repository.WorkflowRepository;
import com.scheduler.workflow.DAGExecutor;
import com.scheduler.workflow.WorkflowValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final JobRepository jobRepository;
    private final DependencyRepository dependencyRepository;
    private final WorkflowValidator workflowValidator;
    private final DAGExecutor dagExecutor;

    public WorkflowService(WorkflowRepository workflowRepository,
                           JobRepository jobRepository,
                           DependencyRepository dependencyRepository,
                           WorkflowValidator workflowValidator,
                           DAGExecutor dagExecutor) {
        this.workflowRepository = workflowRepository;
        this.jobRepository = jobRepository;
        this.dependencyRepository = dependencyRepository;
        this.workflowValidator = workflowValidator;
        this.dagExecutor = dagExecutor;
    }

    @Transactional
    public Workflow createAndStartWorkflow(WorkflowRequest request) {
        workflowValidator.validate(request);

        Workflow workflow = new Workflow();
        workflow.setName(request.getName());
        workflow.setDescription(request.getDescription());
        workflow.setStatus("CREATED");
        Workflow savedWorkflow = workflowRepository.save(workflow);

        Map<String, Job> createdJobs = new HashMap<>();
        for (WorkflowRequest.WorkflowTask task : request.getTasks()) {
            Job job = new Job();
            job.setName(request.getName() + ":" + task.getTaskKey());
            job.setType(JobType.WORKFLOW_TASK);
            job.setStatus(JobStatus.PENDING);
            job.setPayload(task.getPayload());
            job.setMaxRetries(task.getMaxRetries() != null ? task.getMaxRetries() : 3);
            job.setTimeoutSeconds(task.getTimeoutSeconds() != null ? task.getTimeoutSeconds() : 300);
            job.setWorkflowId(savedWorkflow.getId());
            job.setTaskKey(task.getTaskKey());
            createdJobs.put(task.getTaskKey(), jobRepository.save(job));
        }

        for (WorkflowRequest.WorkflowTask task : request.getTasks()) {
            if (task.getDependsOn() == null) {
                continue;
            }
            Job job = createdJobs.get(task.getTaskKey());
            for (String depKey : task.getDependsOn()) {
                Job depJob = createdJobs.get(depKey);
                JobDependency dependency = new JobDependency();
                dependency.setWorkflowId(savedWorkflow.getId());
                dependency.setJobId(job.getId());
                dependency.setDependsOnJobId(depJob.getId());
                dependencyRepository.save(dependency);
            }
        }

        dagExecutor.startWorkflow(savedWorkflow.getId());
        return workflowRepository.findById(savedWorkflow.getId()).orElse(savedWorkflow);
    }

    public Workflow getWorkflow(Long id) {
        return workflowRepository.findById(id)
                .orElseThrow(() -> new WorkflowException("Workflow not found with id: " + id));
    }

    public List<Workflow> getAllWorkflows() {
        return workflowRepository.findAll();
    }

    public List<Job> getWorkflowJobs(Long workflowId) {
        return jobRepository.findByWorkflowId(workflowId);
    }
}
