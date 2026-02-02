package com.psu.training.common.exception;

/**
 * Exception thrown when a business rule is violated.
 * 
 * This exception is used throughout the application to enforce
 * domain-specific business rules at the service layer.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }

    public BusinessRuleException(String message, Throwable cause) {
        super(message, cause);
    }
}
