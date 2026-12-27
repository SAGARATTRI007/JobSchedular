package com.scheduler.worker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class JobConsumer {

    private static final Logger log = LoggerFactory.getLogger(JobConsumer.class);

    private final JobWorker jobWorker;

    public JobConsumer(JobWorker jobWorker) {
        this.jobWorker = jobWorker;
    }

    @KafkaListener(
            topics = "${scheduler.topics.jobs:scheduler.jobs}",
            groupId = "${spring.kafka.consumer.group-id:job-scheduler-workers}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(Map<String, Object> message, Acknowledgment acknowledgment) {
        try {
            Object rawJobId = message.get("jobId");
            Long jobId = rawJobId instanceof Number
                    ? ((Number) rawJobId).longValue()
                    : Long.parseLong(String.valueOf(rawJobId));
            String name = String.valueOf(message.getOrDefault("name", "unknown"));
            String payload = message.get("payload") != null ? String.valueOf(message.get("payload")) : "";

            log.debug("Received job {} from Kafka", jobId);
            jobWorker.execute(jobId, name, payload);
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Error processing Kafka job message: {}", e.getMessage(), e);
            acknowledgment.acknowledge();
        }
    }
}
