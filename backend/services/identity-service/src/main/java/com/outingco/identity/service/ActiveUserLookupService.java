package com.outingco.identity.service;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.response.EligibleUserResponse;
import com.outingco.identity.dto.response.UserEligibilityResponse;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Pageable;

/** T03-8 STUB (tester): XF-02.2 lookup of Active, non-deleted staff users for other services. */
public interface ActiveUserLookupService {

    PageResponse<EligibleUserResponse> listActive(Pageable pageable);

    /** Only the Active, non-deleted users among {@code ids}; unknown ids are ignored. */
    List<EligibleUserResponse> findActive(Collection<Long> ids);

    /** Inactive -> eligible false. Missing or deleted -> NotFoundException. */
    UserEligibilityResponse eligibility(Long userId);
}
