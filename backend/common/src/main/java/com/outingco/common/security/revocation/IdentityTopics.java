package com.outingco.common.security.revocation;

/**
 * Kafka topics owned by identity-service (auto-create is disabled; they are declared by {@link IdentityTopicsConfig}).
 * Record key = staff user id, so every event of one user is ordered within a partition. Value = JSON.
 */
public final class IdentityTopics {

    /** {@link SessionRevokedEvent}: logout, deactivate, login account deleted, user deleted. */
    public static final String SESSION_REVOKED = "identity.session.revoked";
    /** {@link UserAccessChangedEvent}: the user's access version was raised (permissions changed, deactivated ...). */
    public static final String USER_ACCESS_CHANGED = "identity.user.access-changed";

    private IdentityTopics() {
    }
}
