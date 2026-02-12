package com.psu.training.nomination.domain;

/**
 * Status of an individual nominee within a request.
 */
public enum NomineeStatus {
    /**
     * Nominee is drafted but not yet finalized in the request.
     */
    DRAFT,

    /**
     * Nominee is finalized and part of the submitted request.
     */
    FINALIZED
}
