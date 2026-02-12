package com.psu.training.feedback.domain;

/**
 * Feedback status enum.
 * 
 * Lifecycle:
 * PENDING → SUBMITTED → REVIEWED
 */
public enum FeedbackStatus {

    /**
     * Feedback not yet submitted (draft state)
     */
    PENDING,

    /**
     * Feedback submitted by employee
     */
    SUBMITTED,

    /**
     * Feedback reviewed by admin
     */
    REVIEWED
}
