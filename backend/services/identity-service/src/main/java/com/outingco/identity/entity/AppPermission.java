package com.outingco.identity.entity;

import com.outingco.common.security.Permission;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** System-defined permission {@code Resource / Feature / Action} (file 03 §3.4, UM-07). Read-only in the app. */
@Entity
@Table(name = "app_permission")
public class AppPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "resource", nullable = false, length = 64, updatable = false)
    private String resource;

    @Column(name = "feature", nullable = false, length = 100, updatable = false)
    private String feature;

    @Column(name = "action", nullable = false, length = 50, updatable = false)
    private String action;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected AppPermission() {
    }

    public AppPermission(Permission permission, Instant createdAt) {
        this.resource = permission.resource();
        this.feature = permission.feature();
        this.action = permission.action();
        this.createdAt = createdAt;
    }

    public Permission toPermission() {
        return new Permission(resource, feature, action);
    }

    public Long getId() { return id; }
    public String getResource() { return resource; }
    public String getFeature() { return feature; }
    public String getAction() { return action; }
    public String getDescription() { return description; }
}
