package com.outingco.identity.repository;

import com.outingco.identity.entity.Credential;
import com.outingco.identity.entity.IssuingState;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/** T12-2 STUB (tester). Soft-deleted rows are filtered by @SQLRestriction. */
public interface CredentialRepository extends JpaRepository<Credential, Long> {

    Page<Credential> findByStaffUserId(Long staffUserId, Pageable pageable);

    /** Uniqueness (type, number, state) among non-deleted credentials (AC-WS-23). */
    boolean existsByCredentialTypeIdAndNumberAndIssuingState(Long typeId, String number, IssuingState state);

    boolean existsByCredentialTypeIdAndNumberAndIssuingStateAndIdNot(Long typeId, String number, IssuingState state, Long id);

    /** T12-3: all non-deleted credentials of a user (compliance evaluation). */
    List<Credential> findAllByStaffUserId(Long staffUserId);
}
