package com.outingco.common.security.probe;

/** Response of the SVC-07 test-only probe. */
public record AuthProbeResponse(String service, String check, String userId) {
}
