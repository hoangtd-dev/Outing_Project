package com.outingco.identity.entity;

import com.outingco.common.audit.ActivatableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Locale;
import org.hibernate.annotations.SQLRestriction;

/** T12-1 STUB (tester): credential type (12 §3.1, WS-01). Name trimmed; uniqueness on name_normalized. */
@Entity
@Table(name = "credential_type")
@SQLRestriction("deleted = false")
public class CredentialType extends ActivatableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "name_normalized", nullable = false, length = 100)
    private String nameNormalized;

    @Column(name = "has_expiry", nullable = false)
    private boolean hasExpiry;

    @Column(name = "default_validity_months")
    private Integer defaultValidityMonths;

    @Column(name = "requires_issuing_state", nullable = false)
    private boolean requiresIssuingState;

    @Column(name = "warning_lead_time_days", nullable = false)
    private int warningLeadTimeDays;

    @Column(name = "required_for_driver", nullable = false)
    private boolean requiredForDriver;

    @Column(name = "required_for_support_worker", nullable = false)
    private boolean requiredForSupportWorker;

    @Column(name = "required_for_team_leader", nullable = false)
    private boolean requiredForTeamLeader;

    protected CredentialType() {
    }

    public CredentialType(String name, boolean hasExpiry, Integer defaultValidityMonths, boolean requiresIssuingState,
                          int warningLeadTimeDays, boolean requiredForDriver, boolean requiredForSupportWorker,
                          boolean requiredForTeamLeader) {
        update(name, hasExpiry, defaultValidityMonths, requiresIssuingState, warningLeadTimeDays, requiredForDriver,
                requiredForSupportWorker, requiredForTeamLeader);
    }

    public final void update(String newName, boolean hasExpiry, Integer defaultValidityMonths,
                             boolean requiresIssuingState, int warningLeadTimeDays, boolean requiredForDriver,
                             boolean requiredForSupportWorker, boolean requiredForTeamLeader) {
        this.name = newName.trim();
        this.nameNormalized = this.name.toLowerCase(Locale.ROOT);
        this.hasExpiry = hasExpiry;
        this.defaultValidityMonths = defaultValidityMonths;
        this.requiresIssuingState = requiresIssuingState;
        this.warningLeadTimeDays = warningLeadTimeDays;
        this.requiredForDriver = requiredForDriver;
        this.requiredForSupportWorker = requiredForSupportWorker;
        this.requiredForTeamLeader = requiredForTeamLeader;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getNameNormalized() { return nameNormalized; }
    public boolean isHasExpiry() { return hasExpiry; }
    public Integer getDefaultValidityMonths() { return defaultValidityMonths; }
    public boolean isRequiresIssuingState() { return requiresIssuingState; }
    public int getWarningLeadTimeDays() { return warningLeadTimeDays; }
    public boolean isRequiredForDriver() { return requiredForDriver; }
    public boolean isRequiredForSupportWorker() { return requiredForSupportWorker; }
    public boolean isRequiredForTeamLeader() { return requiredForTeamLeader; }
}
