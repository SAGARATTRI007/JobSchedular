package com.scheduler.scheduler;

import com.scheduler.entity.Job;
import com.scheduler.enums.JobStatus;
import com.scheduler.monitoring.MetricsService;
import com.scheduler.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
public class JobDispatcher {

    private static final Logger log = LoggerFactory.getLogger(JobDispatcher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final JobRepository jobRepository;
    private final MetricsService metricsService;
    private final String jobsTopic;

    public JobDispatcher(
            KafkaTemplate<String, Object> kafkaTemplate,
            JobRepository jobRepository,
            MetricsService metricsService,
            @Value("${scheduler.topics.jobs:scheduler.jobs}") String jobsTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.jobRepository = jobRepository;
        this.metricsService = metricsService;
        this.jobsTopic = jobsTopic;
    }

    public void dispatch(Job job) {
        job.setStatus(JobStatus.QUEUED);
        jobRepository.save(job);

        Map<String, Object> event = new HashMap<>();
        event.put("jobId", job.getId());
        event.put("name", job.getName());
        event.put("type", job.getType().name());
        event.put("payload", job.getPayload());
        event.put("attempt", (job.getRetryCount() != null ? job.getRetryCount() : 0) + 1);
        event.put("dispatchedAt", Instant.now().toString());

        kafkaTemplate.send(jobsTopic, String.valueOf(job.getId()), event);
        metricsService.recordJobDispatched();
        log.info("Dispatched job {} ({}) to Kafka topic {}", job.getId(), job.getName(), jobsTopic);
    }
}
