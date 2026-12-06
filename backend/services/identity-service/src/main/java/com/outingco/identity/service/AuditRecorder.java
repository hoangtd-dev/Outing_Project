package com.outingco.identity.service;

import com.outingco.identity.entity.AuditAction;
import com.outingco.identity.entity.AuditLogEntry;
import com.outingco.identity.entity.AuditOutcome;
import com.outingco.identity.entity.AuthSession;
import com.outingco.identity.entity.EmailAddresses;
import com.outingco.identity.entity.LoginAccount;
import com.outingco.identity.entity.LoginFailureReason;
import com.outingco.identity.entity.LoginMethod;
import com.outingco.identity.entity.SessionEndReason;
import com.outingco.identity.repository.AuditLogRepository;
import java.time.Clock;
import org.springframework.stereotype.Component;

/** Writes security audit records (A-201, GEN-01). Runs inside the caller's transaction. Never receives passwords. */
@Component
public class AuditRecorder {

    static final String TARGET_USER = "STAFF_USER";
    static final String TARGET_LOGIN_ACCOUNT = "LOGIN_ACCOUNT";
    static final String TARGET_SESSION = "SESSION";

    private final AuditLogRepository repository;
    private final Clock clock;

    public AuditRecorder(AuditLogRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public void loginSucceeded(AuthSession session) {
        repository.save(AuditLogEntry.builder(AuditAction.LOGIN, AuditOutcome.SUCCESS, clock.instant())
                .actor(String.valueOf(session.getUserId()))
                .user(session.getUserId())
                .loginAccount(session.getLoginAccountId())
                .session(session.getId())
                .loginMethod(session.getLoginMethod())
                .build());
    }

    /**
     * A-213: the typed login email is kept (trimmed) only when it is a well-formed email; otherwise nothing is stored,
     * protecting against a password typed into the email box.
     */
    public void loginFailed(LoginMethod method, String typedLoginEmail, LoginFailureReason reason) {
        String trimmed = typedLoginEmail == null ? null : typedLoginEmail.trim();
        repository.save(AuditLogEntry.builder(AuditAction.LOGIN, AuditOutcome.FAILURE, clock.instant())
                .loginMethod(method)
                .loginEmail(EmailAddresses.isWellFormed(trimmed) ? trimmed : null)
                .reason(reason.name())
                .build());
    }

    public void loggedOut(AuthSession session) {
        repository.save(AuditLogEntry.builder(AuditAction.LOGOUT, AuditOutcome.SUCCESS, clock.instant())
                .actor(String.valueOf(session.getUserId()))
                .target(TARGET_SESSION, session.getId())
                .user(session.getUserId())
                .loginAccount(session.getLoginAccountId())
                .session(session.getId())
                .loginMethod(session.getLoginMethod())
                .build());
    }

    public void sessionRevoked(AuthSession session, SessionEndReason reason, String actorUserId) {
        repository.save(AuditLogEntry.builder(AuditAction.SESSION_REVOKED, AuditOutcome.SUCCESS, clock.instant())
                .actor(actorUserId)
                .target(TARGET_SESSION, session.getId())
                .user(session.getUserId())
                .loginAccount(session.getLoginAccountId())
                .session(session.getId())
                .reason(reason.name())
                .build());
    }

    public void userDeactivated(Long userId, String actorUserId) {
        userStatusChanged(AuditAction.USER_DEACTIVATED, userId, actorUserId);
    }

    public void userReactivated(Long userId, String actorUserId) {
        userStatusChanged(AuditAction.USER_REACTIVATED, userId, actorUserId);
    }

    public void loginAccountDeleted(LoginAccount account, String actorUserId) {
        repository.save(AuditLogEntry.builder(AuditAction.LOGIN_ACCOUNT_DELETED, AuditOutcome.SUCCESS, clock.instant())
                .actor(actorUserId)
                .target(TARGET_LOGIN_ACCOUNT, account.getId())
                .user(account.getUserId())
                .loginAccount(account.getId())
                .loginMethod(account.getLoginMethod())
                .loginEmail(account.getLoginEmail())
                .build());
    }

    private void userStatusChanged(AuditAction action, Long userId, String actorUserId) {
        repository.save(AuditLogEntry.builder(action, AuditOutcome.SUCCESS, clock.instant())
                .actor(actorUserId)
                .target(TARGET_USER, userId)
                .user(userId)
                .build());
    }

    /** T03-3 STUB (tester). */
    public void userDeleted(Long userId, String actorUserId) {
        throw new UnsupportedOperationException("T03-3 not implemented");
    }

    /** T03-7 STUB (tester): GEN-01 who/when, action ROLE_ASSIGNED, target = user id. */
    public void roleAssigned(Long userId, Long roleId, String actorUserId) {
        throw new UnsupportedOperationException("T03-7 not implemented");
    }

    /** T03-7 STUB (tester): action ROLE_REMOVED, target = user id. */
    public void roleRemoved(Long userId, Long roleId, String actorUserId) {
        throw new UnsupportedOperationException("T03-7 not implemented");
    }
}
