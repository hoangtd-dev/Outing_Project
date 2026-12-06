package com.outingco.identity.service.impl;

import com.outingco.common.security.PermissionChecker;
import com.outingco.identity.client.CaseManagerClientPort;
import com.outingco.identity.dto.response.DeactivationImpactResponse;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.StaffUserImpactService;
import org.springframework.stereotype.Service;

/** T03-9 STUB (tester). */
@Service
public class StaffUserImpactServiceImpl implements StaffUserImpactService {

    private final StaffUserRepository users;
    private final PermissionChecker permissionChecker;
    private final CaseManagerClientPort caseManagerClients;

    public StaffUserImpactServiceImpl(StaffUserRepository users, PermissionChecker permissionChecker,
                                      CaseManagerClientPort caseManagerClients) {
        this.users = users;
        this.permissionChecker = permissionChecker;
        this.caseManagerClients = caseManagerClients;
    }

    @Override
    public DeactivationImpactResponse deactivationImpact(Long userId) {
        throw new UnsupportedOperationException("T03-9 not implemented");
    }
}
