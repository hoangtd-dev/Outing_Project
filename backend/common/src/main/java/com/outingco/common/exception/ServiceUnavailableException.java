package com.outingco.common.exception;

/**
 * SVC-05 / A-212: the session or permission state cannot be determined (e.g. identity-service is down).
 * The request is refused (fail closed) with a result distinct from "unauthenticated"; the session itself is untouched.
 */
public class ServiceUnavailableException extends ApplicationException {

    private final String internalReason;

    public ServiceUnavailableException(String internalReason, Throwable cause) {
        super(ErrorCode.SERVICE_UNAVAILABLE, null);
        if (cause != null) {
            initCause(cause);
        }
        this.internalReason = internalReason;
    }

    /** For logs only, never returned to the client. */
    public String getInternalReason() { return internalReason; }
}
