package com.scheduler.repository;

import com.scheduler.entity.JobExecution;
import com.scheduler.enums.ExecutionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobExecutionRepository extends JpaRepository<JobExecution, Long> {

    List<JobExecution> findByJobIdOrderByCreatedAtDesc(Long jobId);

    Optional<JobExecution> findTopByJobIdOrderByCreatedAtDesc(Long jobId);

    @Query("SELECT e FROM JobExecution e WHERE e.status = :status AND e.startedAt < :cutoff")
    List<JobExecution> findStaleExecutions(@Param("status") ExecutionStatus status,
                                           @Param("cutoff") Instant cutoff);

    long countByStatus(ExecutionStatus status);
}
