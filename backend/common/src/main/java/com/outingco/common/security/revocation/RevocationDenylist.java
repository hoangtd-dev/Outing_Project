package com.outingco.common.security.revocation;

import com.outingco.common.security.token.AccessTokenClaims;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory denylist of one service instance, fed by the identity revocation topics:
 * revoked session ids, and per-user minimum access version. Every entry expires after the longest possible token
 * lifetime (it can no longer match a token that passes verification), so memory stays bounded.
 *
 * <p>Applying events is idempotent (set insert / max), so Kafka redeliveries and the start-up replay are harmless.
 * Keys never collide with new data in production: session ids are random UUIDs and user ids are never reused
 * (AUTO_INCREMENT, soft delete).
 *
 * <p>No fail-closed on staleness (coordinator decision, A-218): if events are late or lost, a revoked token is
 * accepted at most until its {@code exp}, i.e. at most max-token-lifetime (X) after issue.
 */
public class RevocationDenylist {

    private final Map<String, Instant> revokedSessions = new ConcurrentHashMap<>();
    private final Map<String, VersionFloor> versionFloors = new ConcurrentHashMap<>();
    private final Duration entryTtl;
    private final Clock clock;

    /** @param entryTtl max token lifetime plus clock skew margin */
    public RevocationDenylist(Duration entryTtl, Clock clock) {
        this.entryTtl = entryTtl;
        this.clock = clock;
    }

    public void apply(SessionRevokedEvent event) {
        Instant purgeAfter = event.occurredAt().plus(entryTtl);
        for (String sessionId : event.sessionIds()) {
            revokedSessions.merge(sessionId, purgeAfter, (a, b) -> a.isAfter(b) ? a : b);
        }
    }

    public void apply(UserAccessChangedEvent event) {
        VersionFloor floor = new VersionFloor(event.accessVersion(), event.occurredAt().plus(entryTtl));
        versionFloors.merge(event.userId(), floor, VersionFloor::max);
    }

    public boolean isRevoked(AccessTokenClaims claims) {
        if (revokedSessions.containsKey(claims.sessionId())) {
            return true;
        }
        VersionFloor floor = versionFloors.get(claims.userId());
        return floor != null && claims.accessVersion() < floor.version();
    }

    public void purgeExpired() {
        Instant now = clock.instant();
        revokedSessions.values().removeIf(purgeAfter -> purgeAfter.isBefore(now));
        versionFloors.values().removeIf(floor -> floor.purgeAfter().isBefore(now));
    }

    int size() {
        return revokedSessions.size() + versionFloors.size();
    }

    private record VersionFloor(long version, Instant purgeAfter) {
        static VersionFloor max(VersionFloor a, VersionFloor b) {
            long version = Math.max(a.version, b.version);
            Instant purge = a.purgeAfter.isAfter(b.purgeAfter) ? a.purgeAfter : b.purgeAfter;
            return new VersionFloor(version, purge);
        }
    }
}
