package com.psu.training.common.exception;

/**
 * Exception thrown when an invalid program state transition is attempted.
 * 
 * Valid transitions: CREATED → SCHEDULED → CONDUCTED → CLOSED
 * No backward transitions are allowed.
 */
public class InvalidStateTransitionException extends BusinessRuleException {

    public InvalidStateTransitionException(String message) {
        super(message);
    }

    public InvalidStateTransitionException(String fromState, String toState) {
        super(String.format("Invalid state transition from %s to %s", fromState, toState));
    }
}
