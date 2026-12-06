package com.outingco.identity.service.compliance;

/** T12-3 (WS-05 message): why a required type is not satisfied. */
public enum ComplianceGapReason {
    MISSING,
    UNVERIFIED,
    EXPIRED,
    REVOKED
}
