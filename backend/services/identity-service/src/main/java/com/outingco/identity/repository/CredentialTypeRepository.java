package com.outingco.identity.repository;

import com.outingco.identity.entity.CredentialType;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/** T12-1 STUB (tester). Non-deleted rows only (SQLRestriction). */
public interface CredentialTypeRepository extends JpaRepository<CredentialType, Long> {

    boolean existsByNameNormalized(String nameNormalized);

    boolean existsByNameNormalizedAndIdNot(String nameNormalized, Long id);

    /** Selectable for new credentials (GEN-03, AC-WS-18). */
    Page<CredentialType> findAllByActiveTrue(Pageable pageable);

    /** T12-3: Active, non-deleted types (required-type resolution). */
    List<CredentialType> findAllByActiveTrue();
}
