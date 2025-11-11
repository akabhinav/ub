package com.uber.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemHealth {

    private String status;
    private LocalDateTime timestamp;
    private Map<String, ServiceHealth> services;
    private DatabaseHealth database;
    private CacheHealth cache;
    private QueueHealth queue;
    private Map<String, Object> metrics;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ServiceHealth {
        private String name;
        private String status;
        private Long responseTime;
        private String version;
        private LocalDateTime lastChecked;
        private String errorMessage;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DatabaseHealth {
        private String status;
        private Long connectionPoolSize;
        private Long activeConnections;
        private Long responseTime;
        private String errorMessage;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CacheHealth {
        private String status;
        private Long hitRate;
        private Long missRate;
        private Long evictionCount;
        private String errorMessage;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class QueueHealth {
        private String status;
        private Long pendingMessages;
        private Long processedMessages;
        private Long failedMessages;
        private String errorMessage;
    }
}
