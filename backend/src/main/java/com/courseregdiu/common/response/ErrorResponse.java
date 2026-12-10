package com.courseregdiu.common.response;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;

/**
 * Standardized error payload returned by GlobalExceptionHandler.
 */
public class ErrorResponse {
    private final boolean success = false;
    private final int status;
    private final String error;
    private final String message;
    private final Map<String, String> fieldErrors;
    private final Instant timestamp;

    public ErrorResponse(int status, String error, String message, Map<String, String> fieldErrors) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.fieldErrors = fieldErrors == null ? Collections.emptyMap() : Collections.unmodifiableMap(fieldErrors);
        this.timestamp = Instant.now();
    }

    public ErrorResponse(int status, String error, String message) {
        this(status, error, message, Collections.emptyMap());
    }

    public boolean isSuccess() {
        return success;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
