package com.scheduler.workflow;

import com.scheduler.entity.Job;
import com.scheduler.entity.JobDependency;
import com.scheduler.enums.JobStatus;
import com.scheduler.repository.DependencyRepository;
import com.scheduler.repository.JobRepository;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class DependencyResolver {

    private final DependencyRepository dependencyRepository;
    private final JobRepository jobRepository;

    public DependencyResolver(DependencyRepository dependencyRepository, JobRepository jobRepository) {
        this.dependencyRepository = dependencyRepository;
        this.jobRepository = jobRepository;
    }

    public List<Job> findReadyJobs(Long workflowId) {
        List<Job> workflowJobs = jobRepository.findByWorkflowId(workflowId);
        List<JobDependency> dependencies = dependencyRepository.findByWorkflowId(workflowId);

        Map<Long, Job> jobById = workflowJobs.stream()
                .collect(Collectors.toMap(Job::getId, j -> j));

        Map<Long, List<Long>> depsByJob = new HashMap<>();
        for (JobDependency dep : dependencies) {
            depsByJob.computeIfAbsent(dep.getJobId(), k -> new ArrayList<>()).add(dep.getDependsOnJobId());
        }

        List<Job> ready = new ArrayList<>();
        for (Job job : workflowJobs) {
            if (job.getStatus() != JobStatus.PENDING) {
                continue;
            }
            List<Long> requiredIds = depsByJob.getOrDefault(job.getId(), Collections.emptyList());
            boolean allCompleted = requiredIds.stream()
                    .map(jobById::get)
                    .allMatch(depJob -> depJob != null && depJob.getStatus() == JobStatus.COMPLETED);
            if (allCompleted) {
                ready.add(job);
            }
        }
        return ready;
    }
}
