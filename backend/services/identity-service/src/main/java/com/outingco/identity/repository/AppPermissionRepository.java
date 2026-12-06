package com.outingco.identity.repository;

import com.outingco.identity.entity.AppPermission;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppPermissionRepository extends JpaRepository<AppPermission, Long> {

    Optional<AppPermission> findByResourceAndFeatureAndAction(String resource, String feature, String action);

    /** Effective permission (UM-10): distinct union over all non-deleted roles assigned to the user. */
    @Query(value = """
            SELECT DISTINCT p.* FROM app_permission p
            JOIN role_permission rp ON rp.permission_id = p.id
            JOIN app_role r ON r.id = rp.role_id AND r.deleted = FALSE
            JOIN user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = :userId
            ORDER BY p.resource, p.feature, p.action
            """, nativeQuery = true)
    List<AppPermission> findEffectiveForUser(@Param("userId") Long userId);
}
