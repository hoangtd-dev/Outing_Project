package com.outingco.identity.repository;

import com.outingco.identity.entity.StaffUser;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StaffUserRepository extends JpaRepository<StaffUser, Long> {

    /** Row lock (SELECT ... FOR UPDATE) serialising login vs deactivate/delete on the same user. Hides deleted users. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from StaffUser u where u.id = :id")
    Optional<StaffUser> findByIdForUpdate(@Param("id") Long id);

    boolean existsByEmailNormalized(String emailNormalized);

    /** T03-1 STUB (tester): UM-02 / A-19 global uniqueness, INCLUDING soft-deleted users (bypasses @SQLRestriction). */
    default boolean existsByEmailNormalizedIncludingDeleted(String emailNormalized) {
        throw new UnsupportedOperationException("T03-1 not implemented");
    }

    /**
     * Ids of users satisfying the Admin definition (Glossary, A-48): Active, not deleted, at least one non-deleted
     * login account, and every permission of the minimum set through non-deleted roles.
     */
    @Query(value = """
            SELECT u.id FROM staff_user u
            WHERE u.active = TRUE AND u.deleted = FALSE
              AND EXISTS (SELECT 1 FROM login_account la WHERE la.user_id = u.id AND la.deleted = FALSE)
              AND (SELECT COUNT(DISTINCT p.id)
                     FROM user_role ur
                     JOIN app_role r ON r.id = ur.role_id AND r.deleted = FALSE
                     JOIN role_permission rp ON rp.role_id = r.id
                     JOIN app_permission p ON p.id = rp.permission_id
                    WHERE ur.user_id = u.id
                      AND CONCAT(p.resource, '/', p.feature, '/', p.action) IN (:requiredAuthorities)) = :requiredCount
            """, nativeQuery = true)
    List<Long> findAdminUserIds(@Param("requiredAuthorities") Collection<String> requiredAuthorities,
                                @Param("requiredCount") long requiredCount);
}
