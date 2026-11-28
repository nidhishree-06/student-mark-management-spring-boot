package com.college.studentmark.exception;

/**
 * Thrown when a client request contains invalid data that fails service-level validation.
 * Handled by GlobalExceptionHandler to return a 400 response.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
