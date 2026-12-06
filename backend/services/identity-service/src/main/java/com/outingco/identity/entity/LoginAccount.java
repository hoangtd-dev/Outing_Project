package com.outingco.identity.entity;

import com.outingco.common.audit.SoftDeletableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.SQLRestriction;

/**
 * Login account (file 03 §3.2). Local accounts carry a one-way password hash (NFR-01), Microsoft accounts an
 * External ID (A-56, A-210). Not editable in v1 (A-68). Deleted accounts are invisible and cannot sign in (BR-2).
 */
@Entity
@Table(name = "login_account")
@SQLRestriction("deleted = false")
public class LoginAccount extends SoftDeletableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "login_method", nullable = false, length = 16, updatable = false)
    private LoginMethod loginMethod;

    @Column(name = "login_email", nullable = false, length = 254, updatable = false)
    private String loginEmail;

    @Column(name = "login_email_normalized", nullable = false, length = 254, updatable = false)
    private String loginEmailNormalized;

    @Column(name = "password_hash", length = 255, updatable = false)
    private String passwordHash;

    @Column(name = "external_id", length = 255, updatable = false)
    private String externalId;

    protected LoginAccount() {
    }

    private LoginAccount(Long userId, LoginMethod method, String loginEmail, String passwordHash, String externalId) {
        this.userId = userId;
        this.loginMethod = method;
        this.loginEmail = loginEmail.trim();
        this.loginEmailNormalized = EmailAddresses.normalize(loginEmail);
        this.passwordHash = passwordHash;
        this.externalId = externalId;
    }

    public static LoginAccount local(Long userId, String loginEmail, String passwordHash) {
        return new LoginAccount(userId, LoginMethod.LOCAL, loginEmail, passwordHash, null);
    }

    public static LoginAccount microsoft(Long userId, String loginEmail, String externalId) {
        return new LoginAccount(userId, LoginMethod.MICROSOFT, loginEmail, null, externalId);
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public LoginMethod getLoginMethod() { return loginMethod; }
    public String getLoginEmail() { return loginEmail; }
    public String getLoginEmailNormalized() { return loginEmailNormalized; }
    public String getPasswordHash() { return passwordHash; }
    public String getExternalId() { return externalId; }

    @Override
    public String toString() {
        return "LoginAccount[id=" + id + ", userId=" + userId + ", method=" + loginMethod + "]";
    }
}
