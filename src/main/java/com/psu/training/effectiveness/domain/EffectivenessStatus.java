package com.psu.training.effectiveness.domain;

/**
 * Effectiveness Evaluation Status Enum
 * 
 * Lifecycle: PENDING → SENT → RECEIVED → REVIEWED
 * 
 * Maps to legacy concepts:
 * - SENT = EFF_SEND date populated
 * - RECEIVED = EFF_RCVD date populated
 */
public enum EffectivenessStatus {
    /**
     * Effectiveness record created but form not yet sent
     */
    PENDING,

    /**
     * Form sent to employee/supervisor for evaluation
     * Legacy: EFF_SEND date
     */
    SENT,

    /**
     * Response received from employee/supervisor
     * Legacy: EFF_RCVD date
     */
    RECEIVED,

    /**
     * Reviewed by training admin
     */
    REVIEWED
}
