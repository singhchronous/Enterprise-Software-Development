package com.academicerp.salary.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;

/**
 * An expected error with its HTTP status, e.g. 404 "Employee not found" or
 * 409 "Salary for November 2026 is already recorded". Services throw it;
 * GlobalExceptionHandler turns it into an ApiError.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final Map<String, String> fieldErrors;

    public ApiException(HttpStatus status, String message) {
        this(status, message, null);
    }

    public ApiException(HttpStatus status, String message, Map<String, String> fieldErrors) {
        super(message);
        this.status = status;
        this.fieldErrors = fieldErrors;
    }

    /** A 400 about one field, shown next to that field in the form. */
    public static ApiException badField(String field, String reason) {
        return new ApiException(HttpStatus.BAD_REQUEST, "Validation failed", Map.of(field, reason));
    }

    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, message);
    }

    public HttpStatus getStatus() {
        return status;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
