package com.psu.training.governance.domain;

/**
 * Type of state transition for audit and reporting purposes.
 */
public enum TransitionType {
    NORMAL("Normal workflow transition"),
    RESCHEDULE("Program rescheduled"),
    CANCELLATION("Program cancelled"),
    CORRECTION("Administrative correction"),
    SYSTEM("System-triggered transition");

    private final String description;

    TransitionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
