package com.outingco.identity.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Login session bound to one user AND one login account (AUTH-02, needed for BR-2). Lifetime is absolute from
 * login, never extended (AUTH-22, A-206): access tokens and refreshes never go past {@link #getExpiresAt()}.
 * Only the SHA-256 of the current opaque refresh token is stored; it is rotated on every refresh.
 */
@Entity
@Table(name = "auth_session")
public class AuthSession {

    @Id
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "refresh_token_hash", length = 64, nullable = false)
    private String refreshTokenHash;

    @Column(name = "previous_refresh_token_hash", length = 64)
    private String previousRefreshTokenHash;

    @Column(name = "refresh_rotated_at")
    private Instant refreshRotatedAt;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "login_account_id", nullable = false, updatable = false)
    private Long loginAccountId;

    @Enumerated(EnumType.STRING)
    @Column(name = "login_method", nullable = false, length = 16, updatable = false)
    private LoginMethod loginMethod;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false, updatable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "revoke_reason", length = 32)
    private SessionEndReason revokeReason;

    @Column(name = "revoked_by", length = 64)
    private String revokedBy;

    protected AuthSession() {
    }

    public AuthSession(String refreshTokenHash, LoginAccount account, Instant createdAt, Instant expiresAt) {
        this.id = UUID.randomUUID().toString();
        this.refreshTokenHash = refreshTokenHash;
        this.userId = account.getUserId();
        this.loginAccountId = account.getId();
        this.loginMethod = account.getLoginMethod();
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    /** Not revoked and not past its absolute expiry. User/account state is checked separately by the caller. */
    public boolean isOpenAt(Instant now) {
        return revokedAt == null && now.isBefore(expiresAt);
    }

    /** Refresh token rotation: the previous refresh token stops working but is remembered for reuse detection. */
    public void rotateRefreshToken(String newRefreshTokenHash, Instant when) {
        this.previousRefreshTokenHash = this.refreshTokenHash;
        this.refreshTokenHash = newRefreshTokenHash;
        this.refreshRotatedAt = when;
    }

    public void end(SessionEndReason reason, String actorUserId, Instant when) {
        this.revokedAt = when;
        this.revokeReason = reason;
        this.revokedBy = actorUserId;
    }

    public String getId() { return id; }
    public String getRefreshTokenHash() { return refreshTokenHash; }
    public String getPreviousRefreshTokenHash() { return previousRefreshTokenHash; }
    public Instant getRefreshRotatedAt() { return refreshRotatedAt; }
    public Long getUserId() { return userId; }
    public Long getLoginAccountId() { return loginAccountId; }
    public LoginMethod getLoginMethod() { return loginMethod; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getRevokedAt() { return revokedAt; }
    public SessionEndReason getRevokeReason() { return revokeReason; }
    public String getRevokedBy() { return revokedBy; }
}
