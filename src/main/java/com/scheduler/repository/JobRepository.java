package com.scheduler.repository;

import com.scheduler.entity.Job;
import com.scheduler.enums.JobStatus;
import com.scheduler.enums.JobType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByStatus(JobStatus status);

    List<Job> findByTypeAndStatus(JobType type, JobStatus status);

    List<Job> findByWorkflowId(Long workflowId);

    @Query("SELECT j FROM Job j WHERE j.type = :type AND j.status IN :statuses AND j.nextRunAt <= :now ORDER BY j.priority DESC, j.nextRunAt ASC")
    List<Job> findDueJobs(@Param("type") JobType type,
                          @Param("statuses") List<JobStatus> statuses,
                          @Param("now") Instant now);

    @Query("SELECT j FROM Job j WHERE j.status = 'RETRYING' AND j.nextRunAt <= :now ORDER BY j.priority DESC")
    List<Job> findDueRetries(@Param("now") Instant now);

    long countByStatus(JobStatus status);
}
