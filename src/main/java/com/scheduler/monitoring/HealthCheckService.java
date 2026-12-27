package com.scheduler.monitoring;

import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

@Service
public class HealthCheckService {

    private final DataSource dataSource;
    private final RedisConnectionFactory redisConnectionFactory;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public HealthCheckService(DataSource dataSource,
                              RedisConnectionFactory redisConnectionFactory,
                              KafkaTemplate<String, Object> kafkaTemplate) {
        this.dataSource = dataSource;
        this.redisConnectionFactory = redisConnectionFactory;
        this.kafkaTemplate = kafkaTemplate;
    }

    public Map<String, Object> checkHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("database", checkDatabase());
        health.put("redis", checkRedis());
        health.put("kafka", checkKafka());

        boolean allUp = "UP".equals(health.get("database"))
                && "UP".equals(health.get("redis"))
                && "UP".equals(health.get("kafka"));
        health.put("status", allUp ? "UP" : "DEGRADED");
        return health;
    }

    private String checkDatabase() {
        try (Connection conn = dataSource.getConnection()) {
            return conn.isValid(2) ? "UP" : "DOWN";
        } catch (Exception e) {
            return "DOWN";
        }
    }

    private String checkRedis() {
        try (var conn = redisConnectionFactory.getConnection()) {
            return "PONG".equalsIgnoreCase(conn.ping()) ? "UP" : "DOWN";
        } catch (Exception e) {
            return "DOWN";
        }
    }

    private String checkKafka() {
        try {
            return kafkaTemplate.getProducerFactory() != null ? "UP" : "DOWN";
        } catch (Exception e) {
            return "DOWN";
        }
    }
}
