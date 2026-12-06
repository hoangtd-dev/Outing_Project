package com.outingco.identity.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Records a seed item already applied once, so re-runs never recreate it (A-211). */
@Entity
@Table(name = "seed_marker")
public class SeedMarker {

    @Id
    @Column(name = "item_key", length = 191, nullable = false, updatable = false)
    private String itemKey;

    @Column(name = "ref_id", updatable = false)
    private Long refId;

    @Column(name = "applied_at", nullable = false, updatable = false)
    private Instant appliedAt;

    protected SeedMarker() {
    }

    public SeedMarker(String itemKey, Long refId, Instant appliedAt) {
        this.itemKey = itemKey;
        this.refId = refId;
        this.appliedAt = appliedAt;
    }

    public String getItemKey() { return itemKey; }
    public Long getRefId() { return refId; }
}
