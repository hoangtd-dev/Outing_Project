package com.outingco.common.audit;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

/**
 * GEN-03: Active flag (user, client, service price, venue, template, assessment).
 * Inactive records stay visible in lists/history but must not be selectable for new work.
 * Deactivate and reactivate are both allowed (A-51). Who/when is captured by GEN-01 audit columns.
 */
@MappedSuperclass
public abstract class ActivatableEntity extends SoftDeletableEntity {

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public void activate() { this.active = true; }
    public void deactivate() { this.active = false; }
    public boolean isActive() { return active; }
}
