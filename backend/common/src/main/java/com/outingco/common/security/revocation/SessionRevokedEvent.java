package com.outingco.common.security.revocation;

import java.time.Instant;
import java.util.List;

/**
 * Sessions that ended before their absolute expiry. Tokens carrying one of these {@code sid}s are refused.
 *
 * @param occurredAt when identity-service committed the revocation; denylist entries live until
 *                   {@code occurredAt + max token lifetime + skew}, after which every token of the session has expired
 */
public record SessionRevokedEvent(String eventId, Instant occurredAt, String userId, List<String> sessionIds,
                                  String reason) {

    public SessionRevokedEvent {
        sessionIds = sessionIds == null ? List.of() : List.copyOf(sessionIds);
    }
}
