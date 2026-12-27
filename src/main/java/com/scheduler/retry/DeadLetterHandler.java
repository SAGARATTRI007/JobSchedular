package com.scheduler.retry;

import com.scheduler.entity.Job;
import com.scheduler.enums.JobStatus;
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
public class DeadLetterHandler {

    private static final Logger log = LoggerFactory.getLogger(DeadLetterHandler.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final JobRepository jobRepository;
    private final String deadLetterTopic;

    public DeadLetterHandler(
            KafkaTemplate<String, Object> kafkaTemplate,
            JobRepository jobRepository,
            @Value("${scheduler.topics.dead-letter:scheduler.jobs.dlq}") String deadLetterTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.jobRepository = jobRepository;
        this.deadLetterTopic = deadLetterTopic;
    }

    public void sendToDeadLetter(Job job, String reason) {
        job.setStatus(JobStatus.DEAD_LETTER);
        jobRepository.save(job);

        Map<String, Object> dlqEvent = new HashMap<>();
        dlqEvent.put("jobId", job.getId());
        dlqEvent.put("jobName", job.getName());
        dlqEvent.put("payload", job.getPayload());
        dlqEvent.put("retryCount", job.getRetryCount());
        dlqEvent.put("reason", reason);
        dlqEvent.put("timestamp", Instant.now().toString());

        kafkaTemplate.send(deadLetterTopic, String.valueOf(job.getId()), dlqEvent);
        log.error("Job {} ({}) moved to Kafka DLQ topic {}: {}", job.getId(), job.getName(), deadLetterTopic, reason);
    }
}
