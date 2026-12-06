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
import java.time.Instant;
import java.time.LocalDate;
import org.hibernate.annotations.SQLRestriction;

/**
 * T12-2 STUB (tester): credential of a staff user (12 §3.2) with the §4 lifecycle guard.
 * Lifecycle methods throw {@link com.outingco.common.exception.BusinessRuleException} when forbidden.
 */
@Entity
@Table(name = "credential")
@SQLRestriction("deleted = false")
public class Credential extends SoftDeletableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "staff_user_id", nullable = false)
    private Long staffUserId;

    @Column(name = "credential_type_id", nullable = false)
    private Long credentialTypeId;

    /** Stored type name so history survives type deletion (WS-01). */
    @Column(name = "type_name", nullable = false, length = 100)
    private String typeName;

    @Column(name = "number", nullable = false, length = 50)
    private String number;

    @Enumerated(EnumType.STRING)
    @Column(name = "issuing_state", length = 3)
    private IssuingState issuingState;

    @Column(name = "licence_class_notes", length = 100)
    private String licenceClassNotes;

    @Column(name = "issue_date")
    private LocalDate issueDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CredentialStatus status = CredentialStatus.UNVERIFIED;

    @Column(name = "verified_by", length = 64)
    private String verifiedBy;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "verification_method", length = 200)
    private String verificationMethod;

    @Column(name = "revoked_by", length = 64)
    private String revokedBy;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "revocation_reason", length = 255)
    private String revocationReason;

    protected Credential() {
    }

    public Credential(Long staffUserId, Long credentialTypeId, String typeName, String number, IssuingState issuingState,
                      String licenceClassNotes, LocalDate issueDate, LocalDate expiryDate) {
        this.staffUserId = staffUserId;
        this.credentialTypeId = credentialTypeId;
        this.typeName = typeName;
        this.number = number == null ? null : number.trim();
        this.issuingState = issuingState;
        this.licenceClassNotes = licenceClassNotes;
        this.issueDate = issueDate;
        this.expiryDate = expiryDate;
    }

    /** Edit. Changing number, state, type or expiry of a Verified credential returns it to Unverified (A-321). Revoked: blocked. */
    public void edit(Long newTypeId, String newTypeName, String newNumber, IssuingState newState, String newNotes,
                     LocalDate newIssueDate, LocalDate newExpiryDate) {
        throw new UnsupportedOperationException("T12-2 not implemented");
    }

    /** Verify (§4): not the holder (A-325), method required, expiry (if any) >= today, only from Unverified. */
    public void verify(String actorUserId, String method, LocalDate today, Instant now) {
        throw new UnsupportedOperationException("T12-2 not implemented");
    }

    /** Revoke (§4): reason required, from Unverified/Verified. */
    public void revoke(String actorUserId, String reason, Instant now) {
        throw new UnsupportedOperationException("T12-2 not implemented");
    }

    /** Valid on date D = Verified, not deleted, not Revoked, no expiry or expiry >= D (A-321). */
    public boolean isValidOn(LocalDate date) {
        throw new UnsupportedOperationException("T12-2 not implemented");
    }

    public Long getId() { return id; }
    public Long getStaffUserId() { return staffUserId; }
    public Long getCredentialTypeId() { return credentialTypeId; }
    public String getTypeName() { return typeName; }
    public String getNumber() { return number; }
    public IssuingState getIssuingState() { return issuingState; }
    public String getLicenceClassNotes() { return licenceClassNotes; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public CredentialStatus getStatus() { return status; }
    public String getVerifiedBy() { return verifiedBy; }
    public Instant getVerifiedAt() { return verifiedAt; }
    public String getVerificationMethod() { return verificationMethod; }
    public String getRevokedBy() { return revokedBy; }
    public Instant getRevokedAt() { return revokedAt; }
    public String getRevocationReason() { return revocationReason; }
}
