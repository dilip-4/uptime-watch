package com.uptimewatch.dto;

import lombok.Data;

import java.util.Map;

@Data
public class AlertEvent {
    private Long monitorId;
    private Long userId;
    private String type; // DOWN or RESOLVED
    private String reason; // optional message

    private Long timestamp;
    private Map<String, String> meta;
}
