package com.freelance.project.exception;

public class EmployeeNotAvailableException extends RuntimeException {
    public EmployeeNotAvailableException(String message) {
        super(message);
    }
    
    public EmployeeNotAvailableException(String message, Throwable cause) {
        super(message, cause);
    }
}