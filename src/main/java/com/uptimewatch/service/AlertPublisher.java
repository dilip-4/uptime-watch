package com.uptimewatch.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uptimewatch.dto.AlertEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AlertPublisher {

    private final StringRedisTemplate redis;

    private final ObjectMapper mapper;

    public static final String STREAM_KEY = "alerts-stream";

    public AlertPublisher(StringRedisTemplate redis, ObjectMapper mapper) {
        this.redis = redis;
        this.mapper = mapper;
    }

    public void publish(AlertEvent ev) {
        try {
            String payload = mapper.writeValueAsString(ev);
            Map<String, String> map = new HashMap<>();
            map.put("payload", payload);
            // XADD alerts-stream * payload <json>
            redis.opsForStream().add(STREAM_KEY, map);
        } catch (Exception ex) {
            // log and continue
            System.err.println("Failed to publish alert event: " + ex.getMessage());
        }
    }
}
