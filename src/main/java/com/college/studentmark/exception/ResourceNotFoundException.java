package com.college.studentmark.exception;

/**
 * Thrown when a requested resource (StudentMark) is not found in the database.
 * Handled by GlobalExceptionHandler to return a 404 response.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
