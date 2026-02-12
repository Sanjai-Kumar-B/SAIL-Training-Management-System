package com.psu.training.nomination.domain;

/**
 * Nomination status enum.
 * 
 * Represents the lifecycle of a training nomination.
 */
public enum NominationStatus {
    /**
     * Employee has been nominated for the training
     */
    NOMINATED,

    /**
     * Employee has confirmed their participation
     */
    CONFIRMED,

    /**
     * Nomination cancelled by admin
     */
    CANCELLED,

    /**
     * Nomination withdrawn by employee
     */
    WITHDRAWN
}
