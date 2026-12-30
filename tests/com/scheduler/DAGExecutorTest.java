package com.scheduler;

import com.scheduler.entity.Job;
import com.scheduler.entity.Workflow;
import com.scheduler.enums.JobStatus;
import com.scheduler.repository.JobRepository;
import com.scheduler.repository.WorkflowRepository;
import com.scheduler.scheduler.JobDispatcher;
import com.scheduler.workflow.DAGExecutor;
import com.scheduler.workflow.DependencyResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DAGExecutorTest {

    @Mock
    private DependencyResolver dependencyResolver;

    @Mock
    private JobDispatcher jobDispatcher;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private WorkflowRepository workflowRepository;

    private DAGExecutor dagExecutor;

    @BeforeEach
    void setUp() {
        dagExecutor = new DAGExecutor(dependencyResolver, jobDispatcher, jobRepository, workflowRepository);
    }

    @Test
    void startWorkflow_dispatchesReadyRootJobs() {
        Workflow wf = new Workflow();
        wf.setId(100L);
        wf.setStatus("CREATED");

        Job rootJob = new Job();
        rootJob.setId(1L);
        rootJob.setStatus(JobStatus.PENDING);

        when(workflowRepository.findById(100L)).thenReturn(Optional.of(wf));
        when(dependencyResolver.findReadyJobs(100L)).thenReturn(List.of(rootJob));

        dagExecutor.startWorkflow(100L);

        assertEquals("RUNNING", wf.getStatus());
        verify(workflowRepository).save(wf);
        verify(jobDispatcher).dispatch(rootJob);
    }

    @Test
    void onTaskCompleted_whenAllJobsCompleted_marksWorkflowCompleted() {
        Workflow wf = new Workflow();
        wf.setId(100L);
        wf.setStatus("RUNNING");

        Job job1 = new Job();
        job1.setId(1L);
        job1.setStatus(JobStatus.COMPLETED);

        Job job2 = new Job();
        job2.setId(2L);
        job2.setStatus(JobStatus.COMPLETED);

        when(jobRepository.findByWorkflowId(100L)).thenReturn(List.of(job1, job2));
        when(workflowRepository.findById(100L)).thenReturn(Optional.of(wf));

        dagExecutor.onTaskCompleted(100L);

        assertEquals("COMPLETED", wf.getStatus());
        verify(workflowRepository).save(wf);
        verifyNoInteractions(jobDispatcher);
    }

    @Test
    void onTaskCompleted_dispatchesNextUnblockedTasks() {
        Job job1 = new Job();
        job1.setId(1L);
        job1.setStatus(JobStatus.COMPLETED);

        Job job2 = new Job();
        job2.setId(2L);
        job2.setStatus(JobStatus.PENDING);

        when(jobRepository.findByWorkflowId(100L)).thenReturn(List.of(job1, job2));
        when(dependencyResolver.findReadyJobs(100L)).thenReturn(List.of(job2));

        dagExecutor.onTaskCompleted(100L);

        verify(jobDispatcher).dispatch(job2);
    }
}
