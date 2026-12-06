package com.outingco.identity.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Access version of a user, carried by access tokens as claim {@code ver}. Absent row = version 0. */
@Entity
@Table(name = "user_access_version")
public class UserAccessVersion {

    @Id
    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "version", nullable = false)
    private long version;

    protected UserAccessVersion() {
    }

    public Long getUserId() { return userId; }
    public long getVersion() { return version; }
}
