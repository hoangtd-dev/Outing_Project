package com.outingco.common.audit;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;

/**
 * GEN-02: delete is always a soft delete (no physical delete, NF-03).
 * Concrete entities should add {@code @SQLRestriction("deleted = false")} so deleted rows are hidden
 * from every query and a direct lookup ends up as "not found" (GEN-06).
 * Note: uniqueness only counts non-deleted rows (root §4 Uniqueness) - enforce in each service's migration/service.
 */
@MappedSuperclass
public abstract class SoftDeletableEntity extends BaseAuditedEntity {

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Column(name = "deleted_by", length = 64)
    private String deletedBy;

    public void markDeleted(String actorId, Instant when) {
        this.deleted = true;
        this.deletedAt = when;
        this.deletedBy = actorId;
    }

    public boolean isDeleted() { return deleted; }
    public Instant getDeletedAt() { return deletedAt; }
    public String getDeletedBy() { return deletedBy; }
}
