package com.scheduler.repository;

import com.scheduler.entity.JobDependency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DependencyRepository extends JpaRepository<JobDependency, Long> {

    List<JobDependency> findByWorkflowId(Long workflowId);

    List<JobDependency> findByJobId(Long jobId);

    List<JobDependency> findByDependsOnJobId(Long dependsOnJobId);
}
