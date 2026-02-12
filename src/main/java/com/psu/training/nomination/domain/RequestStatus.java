package com.psu.training.nomination.domain;

/**
 * Status of a Department Nomination Request.
 */
public enum RequestStatus {
    /**
     * Request is pending action from Department Head.
     */
    PENDING,

    /**
     * Department Head has submitted the nominations.
     */
    SUBMITTED,

    /**
     * Admin has approved the nominations.
     */
    APPROVED,

    /**
     * Admin has rejected the nominations.
     */
    REJECTED
}
