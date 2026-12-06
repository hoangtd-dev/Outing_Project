package com.outingco.identity.entity;

import com.outingco.common.audit.SoftDeletableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.hibernate.annotations.SQLRestriction;

/** Role (file 03 §3.3). A deleted role no longer counts towards effective permission (edge case §9). */
@Entity
@Table(name = "app_role")
@SQLRestriction("deleted = false")
public class Role extends SoftDeletableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 64)
    private String name;

    @Column(name = "name_normalized", nullable = false, length = 64)
    private String nameNormalized;

    @Column(name = "description", length = 255)
    private String description;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "role_permission",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id"))
    private Set<AppPermission> permissions = new HashSet<>();

    protected Role() {
    }

    public Role(String name, String description) {
        rename(name);
        this.description = description;
    }

    public final void rename(String newName) {
        this.name = newName.trim();
        this.nameNormalized = this.name.toLowerCase(Locale.ROOT);
    }

    public void grant(AppPermission permission) {
        permissions.add(permission);
    }

    public void revoke(AppPermission permission) {
        permissions.remove(permission);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Set<AppPermission> getPermissions() { return permissions; }
}
