package com.outingco.identity.service.session;

import com.outingco.identity.config.AuthProperties;
import com.outingco.identity.entity.AuthSession;
import com.outingco.identity.entity.LoginAccount;
import com.outingco.identity.repository.AppPermissionRepository;
import com.outingco.identity.repository.AuthSessionRepository;
import com.outingco.identity.service.AuditRecorder;
import com.outingco.identity.service.access.UserAccessVersionService;
import com.outingco.identity.service.token.AccessTokenIssuer;
import com.outingco.identity.service.token.IssuedAccessToken;
import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Opens a session bound to the user and the login account used (AUTH-02, AUTH-04, AUTH-22) and issues tokens for it:
 * a short-lived signed access token plus an opaque refresh token (rotated on each refresh).
 */
@Component
public class SessionIssuer {

    private final AuthSessionRepository sessions;
    private final AppPermissionRepository permissions;
    private final UserAccessVersionService accessVersions;
    private final AccessTokenIssuer accessTokens;
    private final SessionTokens refreshTokens;
    private final AuditRecorder audit;
    private final AuthProperties properties;
    private final Clock clock;

    public SessionIssuer(AuthSessionRepository sessions, AppPermissionRepository permissions,
                         UserAccessVersionService accessVersions, AccessTokenIssuer accessTokens,
                         SessionTokens refreshTokens, AuditRecorder audit, AuthProperties properties, Clock clock) {
        this.sessions = sessions;
        this.permissions = permissions;
        this.accessVersions = accessVersions;
        this.accessTokens = accessTokens;
        this.refreshTokens = refreshTokens;
        this.audit = audit;
        this.properties = properties;
        this.clock = clock;
    }

    /** Caller must already hold the user's row lock and have verified AUTH-02 conditions. */
    public IssuedSession open(LoginAccount account) {
        String refreshToken = refreshTokens.newToken();
        Instant now = clock.instant();
        AuthSession session = sessions.save(new AuthSession(refreshTokens.hash(refreshToken), account, now,
                now.plus(properties.getSessionDuration())));
        audit.loginSucceeded(session);
        return issue(session, refreshToken, now);
    }

    /** Caller must hold the session row lock and have verified the session is still usable. */
    public IssuedSession refresh(AuthSession session) {
        String refreshToken = refreshTokens.newToken();
        Instant now = clock.instant();
        session.rotateRefreshToken(refreshTokens.hash(refreshToken), now);
        return issue(session, refreshToken, now);
    }

    private IssuedSession issue(AuthSession session, String refreshToken, Instant now) {
        // Version is read BEFORE permissions: if a permission change commits in between, the token carries the old
        // version and is refused once the event arrives (never new version + old permissions).
        long version = accessVersions.current(session.getUserId());
        Set<String> effective = permissions.findEffectiveForUser(session.getUserId()).stream()
                .map(p -> p.toPermission().toAuthority())
                .collect(Collectors.toSet());
        IssuedAccessToken access = accessTokens.issue(session, effective, version, now);
        return new IssuedSession(access.token(), access.expiresAt(), refreshToken, session.getId(), session.getExpiresAt());
    }
}
