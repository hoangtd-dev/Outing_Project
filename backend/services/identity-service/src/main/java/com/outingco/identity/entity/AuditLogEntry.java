package com.outingco.identity.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Append-only security audit record. Never holds a password (NFR-01). Built via {@link Builder}. */
@Entity
@Table(name = "audit_log")
public class AuditLogEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 40, updatable = false)
    private AuditAction action;

    @Enumerated(EnumType.STRING)
    @Column(name = "outcome", nullable = false, length = 16, updatable = false)
    private AuditOutcome outcome;

    @Column(name = "actor_user_id", length = 64, updatable = false)
    private String actorUserId;

    @Column(name = "target_type", length = 32, updatable = false)
    private String targetType;

    @Column(name = "target_id", length = 64, updatable = false)
    private String targetId;

    @Column(name = "user_id", updatable = false)
    private Long userId;

    @Column(name = "login_account_id", updatable = false)
    private Long loginAccountId;

    @Column(name = "session_id", length = 36, updatable = false)
    private String sessionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "login_method", length = 16, updatable = false)
    private LoginMethod loginMethod;

    @Column(name = "login_email", length = 254, updatable = false)
    private String loginEmail;

    @Column(name = "reason", length = 64, updatable = false)
    private String reason;

    protected AuditLogEntry() {
    }

    public static Builder builder(AuditAction action, AuditOutcome outcome, Instant occurredAt) {
        return new Builder(action, outcome, occurredAt);
    }

    public Long getId() { return id; }
    public Instant getOccurredAt() { return occurredAt; }
    public AuditAction getAction() { return action; }
    public AuditOutcome getOutcome() { return outcome; }
    public String getActorUserId() { return actorUserId; }
    public String getTargetType() { return targetType; }
    public String getTargetId() { return targetId; }
    public Long getUserId() { return userId; }
    public Long getLoginAccountId() { return loginAccountId; }
    public String getSessionId() { return sessionId; }
    public LoginMethod getLoginMethod() { return loginMethod; }
    public String getLoginEmail() { return loginEmail; }
    public String getReason() { return reason; }

    public static final class Builder {
        private final AuditLogEntry entry = new AuditLogEntry();

        private Builder(AuditAction action, AuditOutcome outcome, Instant occurredAt) {
            entry.action = action;
            entry.outcome = outcome;
            entry.occurredAt = occurredAt;
        }

        public Builder actor(String actorUserId) { entry.actorUserId = actorUserId; return this; }
        public Builder target(String type, Object id) { entry.targetType = type; entry.targetId = String.valueOf(id); return this; }
        public Builder user(Long userId) { entry.userId = userId; return this; }
        public Builder loginAccount(Long loginAccountId) { entry.loginAccountId = loginAccountId; return this; }
        public Builder session(String sessionId) { entry.sessionId = sessionId; return this; }
        public Builder loginMethod(LoginMethod method) { entry.loginMethod = method; return this; }
        public Builder loginEmail(String loginEmail) { entry.loginEmail = loginEmail; return this; }
        public Builder reason(String reason) { entry.reason = reason; return this; }
        public AuditLogEntry build() { return entry; }
    }
}
