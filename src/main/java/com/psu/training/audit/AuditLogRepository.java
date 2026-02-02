package com.psu.training.audit;

import com.psu.training.audit.domain.AuditAction;
import com.psu.training.audit.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for AuditLog entity.
 * 
 * Package-private to enforce access through AuditService only.
 */
interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    /**
     * Find all audit logs for a specific entity.
     */
    @Query("SELECT al FROM AuditLog al WHERE al.entityType = :entityType " +
            "AND al.entityId = :entityId ORDER BY al.performedAt DESC")
    List<AuditLog> findByEntity(
            @Param("entityType") String entityType,
            @Param("entityId") String entityId);

    /**
     * Find all audit logs by a specific user.
     */
    List<AuditLog> findByPerformedByOrderByPerformedAtDesc(String performedBy);

    /**
     * Find audit logs by action type.
     */
    List<AuditLog> findByActionOrderByPerformedAtDesc(AuditAction action);

    /**
     * Find audit logs within a date range.
     */
    @Query("SELECT al FROM AuditLog al WHERE al.performedAt BETWEEN :startDate AND :endDate " +
            "ORDER BY al.performedAt DESC")
    List<AuditLog> findByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find audit logs by entity type.
     */
    List<AuditLog> findByEntityTypeOrderByPerformedAtDesc(String entityType);

    /**
     * Find audit logs by entity type and action.
     */
    @Query("SELECT al FROM AuditLog al WHERE al.entityType = :entityType " +
            "AND al.action = :action ORDER BY al.performedAt DESC")
    List<AuditLog> findByEntityTypeAndAction(
            @Param("entityType") String entityType,
            @Param("action") AuditAction action);

    /**
     * Find recent audit logs (last N records).
     */
    @Query("SELECT al FROM AuditLog al ORDER BY al.performedAt DESC")
    List<AuditLog> findRecentLogs();

    /**
     * Count audit logs by user.
     */
    long countByPerformedBy(String performedBy);

    /**
     * Count audit logs by action.
     */
    long countByAction(AuditAction action);
}
