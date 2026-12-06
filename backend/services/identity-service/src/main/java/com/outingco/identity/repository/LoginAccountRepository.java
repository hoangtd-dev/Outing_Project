package com.outingco.identity.repository;

import com.outingco.identity.entity.LoginAccount;
import com.outingco.identity.entity.LoginMethod;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** All lookups see non-deleted accounts only (@SQLRestriction on the entity). */
public interface LoginAccountRepository extends JpaRepository<LoginAccount, Long> {

    Optional<LoginAccount> findByLoginMethodAndLoginEmailNormalized(LoginMethod method, String loginEmailNormalized);

    Optional<LoginAccount> findByLoginMethodAndExternalId(LoginMethod method, String externalId);

    Optional<LoginAccount> findByIdAndUserId(Long id, Long userId);

    boolean existsByIdAndUserId(Long id, Long userId);

    /** T03-4: paged list of a user's non-deleted accounts (UM-04, GEN-04). */
    org.springframework.data.domain.Page<LoginAccount> findByUserId(Long userId, org.springframework.data.domain.Pageable pageable);

    List<LoginAccount> findByUserIdOrderByIdAsc(Long userId);

    long countByUserId(Long userId);

    /** Always hits the database (no persistence-context short-cut): used to re-check after taking a lock. */
    boolean existsById(Long id);

    /** T03-4 STUB (tester): A-19 External ID is unique globally, INCLUDING soft-deleted accounts (bypasses @SQLRestriction). */
    default boolean existsByExternalIdIncludingDeleted(String externalId) {
        throw new UnsupportedOperationException("T03-4 not implemented");
    }
}
