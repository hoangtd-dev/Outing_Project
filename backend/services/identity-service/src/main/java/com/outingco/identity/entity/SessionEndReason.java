package com.outingco.identity.entity;

/** Why a session stopped being usable before its absolute expiry. */
public enum SessionEndReason {
    LOGOUT,
    USER_DEACTIVATED,
    USER_DELETED,
    LOGIN_ACCOUNT_DELETED,
    /** A rotated-out refresh token was presented again after the grace window: the token was probably stolen. */
    REFRESH_REUSE
}
