package com.outingco.common.security.revocation;

import static org.assertj.core.api.Assertions.assertThat;

import com.outingco.common.security.token.AccessTokenClaims;
import com.outingco.common.security.TestClock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RevocationDenylistTest {

    private static final Instant NOW = Instant.parse("2026-12-03T10:00:00Z");
    private final TestClock clock = new TestClock(NOW);

    private RevocationDenylist denylist() {
        return new RevocationDenylist(Duration.ofMinutes(16), clock);
    }

    private static AccessTokenClaims token(String user, String session, long version) {
        return new AccessTokenClaims(user, "1", session, Set.of(), version, NOW, NOW.plusSeconds(600));
    }

    @Test
    void revokedSessionIsDeniedOnlyForThatSessionAndRedeliveryIsHarmless() {
        RevocationDenylist denylist = denylist();
        SessionRevokedEvent event = new SessionRevokedEvent("e1", NOW, "5", List.of("s1", "s2"), "LOGOUT");
        denylist.apply(event);
        denylist.apply(event);
        assertThat(denylist.isRevoked(token("5", "s1", 0))).isTrue();
        assertThat(denylist.isRevoked(token("5", "s2", 0))).isTrue();
        assertThat(denylist.isRevoked(token("5", "s3", 0))).isFalse();
        assertThat(denylist.size()).isEqualTo(2);
    }

    @Test
    void accessVersionFloorRejectsOlderTokensRegardlessOfEventOrder() {
        RevocationDenylist denylist = denylist();
        denylist.apply(new UserAccessChangedEvent("e2", NOW, "5", 2, "PERMISSIONS_CHANGED"));
        denylist.apply(new UserAccessChangedEvent("e1", NOW.minusSeconds(5), "5", 1, "PERMISSIONS_CHANGED"));
        assertThat(denylist.isRevoked(token("5", "s", 1))).isTrue();
        assertThat(denylist.isRevoked(token("5", "s", 2))).isFalse();
        assertThat(denylist.isRevoked(token("6", "s", 0))).isFalse();
    }

    @Test
    void entriesArePurgedOnceNoValidTokenCanMatchThem() {
        RevocationDenylist denylist = denylist();
        denylist.apply(new SessionRevokedEvent("e", NOW, "5", List.of("s1"), "LOGOUT"));
        denylist.apply(new UserAccessChangedEvent("e", NOW, "5", 1, "USER_DEACTIVATED"));
        clock.set(NOW.plus(Duration.ofMinutes(15)));
        denylist.purgeExpired();
        assertThat(denylist.size()).isEqualTo(2);
        clock.set(NOW.plus(Duration.ofMinutes(17)));
        denylist.purgeExpired();
        assertThat(denylist.size()).isZero();
    }
}
