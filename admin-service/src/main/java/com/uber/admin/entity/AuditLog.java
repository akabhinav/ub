package com.uber.admin.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    private String id;

    @Indexed
    private Long adminUserId;

    private String adminUsername;

    @Indexed
    private String action;

    @Indexed
    private String resourceType;

    private String resourceId;

    private Map<String, Object> changes;

    private Map<String, Object> metadata;

    @Indexed
    private String ipAddress;

    private String userAgent;

    @Indexed
    private LocalDateTime timestamp;

    private Boolean success;

    private String errorMessage;

    private String endpoint;

    private String httpMethod;

    private Long executionTimeMs;
}
