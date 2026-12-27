package com.scheduler.coordination;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collections;
import java.util.Set;

@Component
public class LeaseManager {

    private static final String WORKER_KEY_PREFIX = "scheduler:worker:";
    private final StringRedisTemplate redisTemplate;

    public LeaseManager(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void registerHeartbeat(String nodeId, String metadata, Duration ttl) {
        redisTemplate.opsForValue().set(WORKER_KEY_PREFIX + nodeId, metadata, ttl);
    }

    public boolean isWorkerAlive(String nodeId) {
        Boolean exists = redisTemplate.hasKey(WORKER_KEY_PREFIX + nodeId);
        return Boolean.TRUE.equals(exists);
    }

    public Set<String> getActiveWorkerKeys() {
        Set<String> keys = redisTemplate.keys(WORKER_KEY_PREFIX + "*");
        return keys != null ? keys : Collections.emptySet();
    }

    public void revokeLease(String nodeId) {
        redisTemplate.delete(WORKER_KEY_PREFIX + nodeId);
    }
}
