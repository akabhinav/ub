package com.uber.admin.repository;

import com.uber.admin.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends MongoRepository<AuditLog, String> {

    Page<AuditLog> findByAdminUserId(Long adminUserId, Pageable pageable);

    List<AuditLog> findByAdminUserIdAndTimestampBetween(Long adminUserId, LocalDateTime start, LocalDateTime end);

    Page<AuditLog> findByAction(String action, Pageable pageable);

    Page<AuditLog> findByResourceType(String resourceType, Pageable pageable);

    List<AuditLog> findByResourceTypeAndResourceId(String resourceType, String resourceId);

    Page<AuditLog> findByTimestampBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    @Query("{ 'timestamp' : { $gte: ?0, $lte: ?1 } }")
    List<AuditLog> findLogsInTimeRange(LocalDateTime start, LocalDateTime end);

    List<AuditLog> findByAdminUsernameAndTimestampAfter(String username, LocalDateTime timestamp);

    long countByAdminUserIdAndTimestampAfter(Long adminUserId, LocalDateTime timestamp);

    Page<AuditLog> findBySuccessFalse(Pageable pageable);
}
