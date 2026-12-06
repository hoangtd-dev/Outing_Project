package com.outingco.identity.repository;

import com.outingco.identity.entity.Role;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoleRepository extends JpaRepository<Role, Long> {

    boolean existsByNameNormalized(String nameNormalized);

    /** T03-5 (A-145): duplicate check on rename, excluding the role itself. Non-deleted only (SQLRestriction). */
    boolean existsByNameNormalizedAndIdNot(String nameNormalized, Long id);

    /** Non-deleted roles currently assigned to the user. */
    @Query(value = """
            SELECT r.* FROM app_role r JOIN user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = :userId AND r.deleted = FALSE ORDER BY r.name
            """, nativeQuery = true)
    List<Role> findAssignedToUser(@Param("userId") Long userId);
}
