package com.psu.training.audit;

import com.psu.training.audit.domain.AuditAction;
import com.psu.training.audit.domain.AuditLog;
import com.psu.training.audit.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for managing audit logs.
 * 
 * This service provides:
 * - Audit trail creation for all system operations
 * - Audit log retrieval and reporting
 * - Integration points for other services to log their actions
 * 
 * Audit logging uses REQUIRES_NEW propagation to ensure logs are saved
 * even if the main transaction fails.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    /**
     * Log an action in the audit trail.
     * 
     * Uses REQUIRES_NEW propagation to ensure audit logs are saved
     * even if the calling transaction fails.
     * 
     * @param entityType  Type of entity
     * @param entityId    Entity ID
     * @param action      Action performed
     * @param performedBy Who performed the action
     * @param oldValue    Old value (optional)
     * @param newValue    New value (optional)
     * @param remarks     Additional remarks (optional)
     * @return Created audit log
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AuditLog logAction(String entityType, String entityId, AuditAction action,
            String performedBy, String oldValue, String newValue,
            String remarks) {
        log.debug("Logging audit: {} - {} - {} by {}", entityType, entityId, action, performedBy);

        AuditLog auditLog = AuditLog.builder()
                .entityType(entityType)
                .entityId(entityId)
                .action(action)
                .performedBy(performedBy)
                .oldValue(oldValue)
                .newValue(newValue)
                .remarks(remarks)
                .build();

        return auditLogRepository.save(auditLog);
    }

    /**
     * Log an action without old/new values.
     * 
     * @param entityType  Type of entity
     * @param entityId    Entity ID
     * @param action      Action performed
     * @param performedBy Who performed the action
     * @return Created audit log
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AuditLog logAction(String entityType, String entityId, AuditAction action,
            String performedBy) {
        return logAction(entityType, entityId, action, performedBy, null, null, null);
    }

    /**
     * Log a program state transition.
     * 
     * @param programId   Program ID
     * @param programCode Program code
     * @param fromStatus  Old status
     * @param toStatus    New status
     * @param performedBy Who performed the transition
     * @return Created audit log
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AuditLog logProgramStateTransition(Long programId, String programCode,
            String fromStatus, String toStatus,
            String performedBy) {
        String remarks = String.format("Program %s transitioned from %s to %s",
                programCode, fromStatus, toStatus);

        return logAction("Program", programId.toString(), AuditAction.STATE_TRANSITION,
                performedBy, fromStatus, toStatus, remarks);
    }

    /**
     * Log attendance record creation/update.
     * 
     * @param attendanceId Attendance ID
     * @param programId    Program ID
     * @param employeeId   Employee ID
     * @param action       Action (CREATE or UPDATE)
     * @param performedBy  Who performed the action
     * @return Created audit log
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AuditLog logAttendanceAction(Long attendanceId, Long programId, String employeeId,
            AuditAction action, String performedBy) {
        String remarks = String.format("Attendance for employee %s in program %d",
                employeeId, programId);

        return logAction("Attendance", attendanceId.toString(), action,
                performedBy, null, null, remarks);
    }

    /**
     * Log training history generation.
     * 
     * @param programId   Program ID
     * @param programCode Program code
     * @param recordCount Number of history records generated
     * @param performedBy Who generated the history
     * @return Created audit log
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AuditLog logHistoryGeneration(Long programId, String programCode,
            int recordCount, String performedBy) {
        String remarks = String.format("Generated %d training history records for program %s",
                recordCount, programCode);

        return logAction("Program", programId.toString(), AuditAction.HISTORY_GENERATION,
                performedBy, null, String.valueOf(recordCount), remarks);
    }

    /**
     * Get audit trail for a specific entity.
     * 
     * @param entityType Entity type
     * @param entityId   Entity ID
     * @return List of audit logs
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditTrail(String entityType, String entityId) {
        log.debug("Retrieving audit trail for {} {}", entityType, entityId);
        return auditLogRepository.findByEntity(entityType, entityId);
    }

    /**
     * Get all actions performed by a user.
     * 
     * @param performedBy User identifier
     * @return List of audit logs
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getActionsByUser(String performedBy) {
        return auditLogRepository.findByPerformedByOrderByPerformedAtDesc(performedBy);
    }

    /**
     * Get audit logs by action type.
     * 
     * @param action Action type
     * @return List of audit logs
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByAction(AuditAction action) {
        return auditLogRepository.findByActionOrderByPerformedAtDesc(action);
    }

    /**
     * Get audit logs within a date range.
     * 
     * @param startDate Start date
     * @param endDate   End date
     * @return List of audit logs
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return auditLogRepository.findByDateRange(startDate, endDate);
    }

    /**
     * Get audit logs by entity type.
     * 
     * @param entityType Entity type
     * @return List of audit logs
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByEntityType(String entityType) {
        return auditLogRepository.findByEntityTypeOrderByPerformedAtDesc(entityType);
    }

    /**
     * Get audit logs by entity type and action.
     * 
     * @param entityType Entity type
     * @param action     Action type
     * @return List of audit logs
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getLogsByEntityTypeAndAction(String entityType, AuditAction action) {
        return auditLogRepository.findByEntityTypeAndAction(entityType, action);
    }

    /**
     * Get recent audit logs.
     * 
     * @return List of recent audit logs
     */
    @Transactional(readOnly = true)
    public List<AuditLog> getRecentLogs() {
        return auditLogRepository.findRecentLogs();
    }

    /**
     * Get audit statistics for a user.
     * 
     * @param performedBy User identifier
     * @return Number of actions performed
     */
    @Transactional(readOnly = true)
    public long getUserActionCount(String performedBy) {
        return auditLogRepository.countByPerformedBy(performedBy);
    }

    /**
     * Get count of specific action type.
     * 
     * @param action Action type
     * @return Number of times action was performed
     */
    @Transactional(readOnly = true)
    public long getActionCount(AuditAction action) {
        return auditLogRepository.countByAction(action);
    }
}
