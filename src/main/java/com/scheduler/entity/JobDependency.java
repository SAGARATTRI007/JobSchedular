package com.scheduler.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "job_dependencies")
public class JobDependency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "workflow_id", nullable = false)
    private Long workflowId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "depends_on_job_id", nullable = false)
    private Long dependsOnJobId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getWorkflowId() { return workflowId; }
    public void setWorkflowId(Long workflowId) { this.workflowId = workflowId; }
    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }
    public Long getDependsOnJobId() { return dependsOnJobId; }
    public void setDependsOnJobId(Long dependsOnJobId) { this.dependsOnJobId = dependsOnJobId; }
}
