package com.outingco.common.security.revocation;

import java.time.Instant;

/**
 * The user's access version became {@code accessVersion}: every token of that user carrying a lower {@code ver} is
 * refused, so a client must refresh to get a token with the current effective permissions (UM-10, XF-02.7).
 * Applying it is idempotent and order independent (the highest version wins).
 *
 * @param reason PERMISSIONS_CHANGED, USER_DEACTIVATED, USER_DELETED (informational)
 */
public record UserAccessChangedEvent(String eventId, Instant occurredAt, String userId, long accessVersion,
                                     String reason) {
}
