package com.psu.training.audit.domain;

/**
 * Audit action types.
 * 
 * Represents different types of actions that can be audited in the system.
 */
public enum AuditAction {
    /**
     * Entity creation
     */
    CREATE,

    /**
     * Entity update
     */
    UPDATE,

    /**
     * Entity deletion
     */
    DELETE,

    /**
     * Program state transition
     */
    STATE_TRANSITION,

    /**
     * Attendance record creation/update
     */
    ATTENDANCE_RECORD,

    /**
     * Training history generation
     */
    HISTORY_GENERATION,

    /**
     * Employee snapshot creation
     */
    EMPLOYEE_SNAPSHOT,

    /**
     * Program scheduling
     */
    PROGRAM_SCHEDULED,

    /**
     * Program conducted
     */
    PROGRAM_CONDUCTED,

    /**
     * Program closed
     */
    PROGRAM_CLOSED,

    /**
     * Migration insert (for data migration utilities)
     */
    MIGRATION_INSERT
}
