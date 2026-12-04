package com.example.demoproject1loginpage.dto;

import java.time.Instant;
import java.util.Map;

public class ApiError {
    private final Instant timestamp = Instant.now();
    private final int status;
    private final String error;
    private final String message;
    private final String path;
    private final String requestId;
    private final Map<String, String> validationErrors;
    public ApiError(int status, String error, String message, String path, String requestId, Map<String, String> validationErrors) {
        this.status = status; this.error = error; this.message = message; this.path = path;
        this.requestId = requestId; this.validationErrors = validationErrors;
    }
    public Instant getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public String getRequestId() { return requestId; }
    public Map<String, String> getValidationErrors() { return validationErrors; }
}
