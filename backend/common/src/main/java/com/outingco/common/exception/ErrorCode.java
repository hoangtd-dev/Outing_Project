package com.outingco.common.exception;

import org.springframework.http.HttpStatus;

/** System-wide error codes - same format in every service so FE handles errors uniformly. */
public enum ErrorCode {
    NOT_FOUND(HttpStatus.NOT_FOUND, "Not found"),
    PERMISSION_DENIED(HttpStatus.FORBIDDEN, "Permission denied"),
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "Authentication required"),
    /** UM-03.2 / AUTH-09: one generic result for every failed login, never revealing the reason. */
    LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "Login failed. Check your login details and try again."),
    /** SVC-05 / A-212: session or permission state cannot be determined (fail closed). Not "unauthenticated". */
    SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "The system is temporarily unavailable. Please try again."),
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Validation failed"),
    BUSINESS_RULE_VIOLATION(HttpStatus.CONFLICT, "Business rule violation"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus status() { return status; }
    public String defaultMessage() { return defaultMessage; }
}
