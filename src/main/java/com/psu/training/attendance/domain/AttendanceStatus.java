package com.psu.training.attendance.domain;

/**
 * Attendance status enumeration.
 */
public enum AttendanceStatus {
    /**
     * Employee was present
     */
    PRESENT,

    /**
     * Employee was absent
     */
    ABSENT,

    /**
     * Employee was present but left early
     */
    PARTIAL,

    /**
     * Employee was on leave
     */
    ON_LEAVE
}
