package com.outingco.identity.service.session;

import com.outingco.identity.entity.AuthSession;
import com.outingco.identity.entity.SessionEndReason;
import com.outingco.identity.messaging.RevocationEventPublisher;
import com.outingco.identity.repository.AuthSessionRepository;
import com.outingco.identity.service.AuditRecorder;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ends sessions (AUTH-17, AUTH-18, AUTH-20). Must run inside the caller's transaction so revocation commits together
 * with the state change and with the {@code identity.session.revoked} event (outbox); the caller's success response
 * (T, AUTH-21) is therefore sent only after all three are durable. Other services refuse the sessions' access tokens
 * once the event reaches them (see README "Revocation latency").
 * Reusable by the CRUD slice for delete user ({@link SessionEndReason#USER_DELETED}).
 */
@Service
public class SessionRevocationService {

    /** Actor recorded when identity-service itself ends a session. */
    public static final String SYSTEM_ACTOR = "system";

    private final AuthSessionRepository sessions;
    private final AuditRecorder audit;
    private final RevocationEventPublisher events;
    private final Clock clock;

    public SessionRevocationService(AuthSessionRepository sessions, AuditRecorder audit,
                                    RevocationEventPublisher events, Clock clock) {
        this.sessions = sessions;
        this.audit = audit;
        this.events = events;
        this.clock = clock;
    }

    /** Refresh-token reuse: ends the session, audited as a revocation by the system, event published. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void revokeForRefreshReuse(AuthSession session) {
        revoke(List.of(session), SessionEndReason.REFRESH_REUSE, SYSTEM_ACTOR, clock.instant());
    }

    /** Logout (A-200): ends one session; not audited as a revocation (the caller audits the logout). */
    @Transactional(propagation = Propagation.MANDATORY)
    public void endByLogout(AuthSession session) {
        session.end(SessionEndReason.LOGOUT, String.valueOf(session.getUserId()), clock.instant());
        audit.loggedOut(session);
        events.sessionsRevoked(session.getUserId(), List.of(session.getId()), SessionEndReason.LOGOUT.name());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public int revokeAllForUser(Long userId, SessionEndReason reason, String actorUserId) {
        Instant now = clock.instant();
        return revoke(sessions.findOpenByUser(userId, now), reason, actorUserId, now);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public int revokeAllForLoginAccount(Long loginAccountId, SessionEndReason reason, String actorUserId) {
        Instant now = clock.instant();
        return revoke(sessions.findOpenByLoginAccount(loginAccountId, now), reason, actorUserId, now);
    }

    private int revoke(List<AuthSession> open, SessionEndReason reason, String actorUserId, Instant now) {
        for (AuthSession session : open) {
            session.end(reason, actorUserId, now);
            audit.sessionRevoked(session, reason, actorUserId);
        }
        open.stream().collect(Collectors.groupingBy(AuthSession::getUserId))
                .forEach((userId, ended) -> events.sessionsRevoked(userId,
                        ended.stream().map(AuthSession::getId).toList(), reason.name()));
        return open.size();
    }
}
