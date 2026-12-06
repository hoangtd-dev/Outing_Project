package com.outingco.identity.service.impl;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.response.EligibleUserResponse;
import com.outingco.identity.dto.response.UserEligibilityResponse;
import com.outingco.identity.repository.AppPermissionRepository;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.ActiveUserLookupService;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/** T03-8 STUB (tester). */
@Service
public class ActiveUserLookupServiceImpl implements ActiveUserLookupService {

    private final StaffUserRepository users;
    private final AppPermissionRepository permissions;

    public ActiveUserLookupServiceImpl(StaffUserRepository users, AppPermissionRepository permissions) {
        this.users = users;
        this.permissions = permissions;
    }

    @Override
    public PageResponse<EligibleUserResponse> listActive(Pageable pageable) {
        throw new UnsupportedOperationException("T03-8 not implemented");
    }

    @Override
    public List<EligibleUserResponse> findActive(Collection<Long> ids) {
        throw new UnsupportedOperationException("T03-8 not implemented");
    }

    @Override
    public UserEligibilityResponse eligibility(Long userId) {
        throw new UnsupportedOperationException("T03-8 not implemented");
    }
}
