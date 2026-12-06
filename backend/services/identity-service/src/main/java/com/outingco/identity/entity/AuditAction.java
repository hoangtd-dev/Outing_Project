package com.outingco.identity.entity;

/** Audited security events (A-201, GEN-01, NFR-05). */
public enum AuditAction {
    LOGIN,
    LOGOUT,
    SESSION_REVOKED,
    USER_DEACTIVATED,
    USER_REACTIVATED,
    LOGIN_ACCOUNT_DELETED,
    /** T03-3 STUB (tester). */
    USER_DELETED,
    /** T03-7 STUB (tester). */
    ROLE_ASSIGNED,
    ROLE_REMOVED
}
