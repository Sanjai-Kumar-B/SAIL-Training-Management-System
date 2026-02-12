package com.psu.training.governance.domain;

/**
 * Program lifecycle status enumeration.
 * 
 * Defines all possible states in the training program lifecycle with strict
 * state machine transitions enforced at service layer.
 * 
 * State Flow:
 * DRAFT → SCHEDULED → NOMINATION_OPEN → NOMINATION_CLOSED → READY_TO_START
 * → IN_PROGRESS → COMPLETED → ATTENDANCE_PENDING → ATTENDANCE_RECORDED
 * → FEEDBACK_PENDING → FEEDBACK_RECORDED → EFFECTIVENESS_PENDING
 * → EFFECTIVENESS_RECORDED → CLOSED
 * 
 * Terminal States: CANCELLED, CLOSED
 * Reschedule: Any pre-execution state → RESCHEDULED → SCHEDULED
 */
public enum ProgramStatus {

    // Planning Phase
    DRAFT("Draft", "Program is being planned"),
    SCHEDULED("Scheduled", "Program scheduled with date and faculty"),
    NOMINATION_OPEN("Nomination Open", "Accepting nominations from department heads"),
    NOMINATION_CLOSED("Nomination Closed", "Nominations finalized"),

    // Execution Phase
    READY_TO_START("Ready to Start", "All preparations complete"),
    IN_PROGRESS("In Progress", "Program is currently running"),
    COMPLETED("Completed", "Program execution finished"),

    // Post-Execution Phase
    ATTENDANCE_PENDING("Attendance Pending", "Waiting for attendance data entry"),
    ATTENDANCE_RECORDED("Attendance Recorded", "Attendance data entered"),
    FEEDBACK_PENDING("Feedback Pending", "Waiting for feedback data entry"),
    FEEDBACK_RECORDED("Feedback Recorded", "Feedback data entered"),
    EFFECTIVENESS_PENDING("Effectiveness Pending", "Waiting for effectiveness review (2-3 months)"),
    EFFECTIVENESS_RECORDED("Effectiveness Recorded", "Effectiveness data entered"),

    // Terminal States
    CLOSED("Closed", "Program lifecycle complete"),
    CANCELLED("Cancelled", "Program cancelled before execution"),
    RESCHEDULED("Rescheduled", "Program moved to different date");

    private final String displayName;
    private final String description;

    ProgramStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if this is a terminal state (no further transitions allowed).
     */
    public boolean isTerminal() {
        return this == CLOSED || this == CANCELLED;
    }

    /**
     * Check if this is a pre-execution state (can be rescheduled).
     */
    public boolean isPreExecution() {
        return this == DRAFT || this == SCHEDULED ||
                this == NOMINATION_OPEN || this == NOMINATION_CLOSED ||
                this == READY_TO_START;
    }

    /**
     * Check if this is a post-execution state (data entry phase).
     */
    public boolean isPostExecution() {
        return this == ATTENDANCE_PENDING || this == ATTENDANCE_RECORDED ||
                this == FEEDBACK_PENDING || this == FEEDBACK_RECORDED ||
                this == EFFECTIVENESS_PENDING || this == EFFECTIVENESS_RECORDED;
    }
}
