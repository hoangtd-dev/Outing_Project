package com.outingco.common.exception;

import java.time.Instant;
import java.util.List;

/** Uniform error body. {@code fieldErrors} is filled only for VALIDATION_FAILED (GEN-07: errors per field). */
public record ErrorResponse(
        String code,
        String message,
        List<FieldError> fieldErrors,
        String path,
        Instant timestamp) {

    public record FieldError(String field, String message) {
    }
}
