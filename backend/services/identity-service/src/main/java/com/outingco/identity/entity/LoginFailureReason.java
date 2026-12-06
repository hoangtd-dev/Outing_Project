package com.outingco.identity.entity;

/** Internal reason of a failed login: stored in audit only, never returned to the user (AUTH-09, A-201). */
public enum LoginFailureReason {
    MISSING_FIELD,
    UNKNOWN_LOGIN,
    WRONG_PASSWORD,
    USER_INACTIVE,
    USER_DELETED,
    PROVIDER_REJECTED
}
