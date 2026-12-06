package com.outingco.identity.service.impl;

import com.outingco.identity.dto.response.RoleDeletionImpactResponse;
import com.outingco.common.security.PermissionChecker;
import com.outingco.identity.messaging.UserEventPublisher;
import com.outingco.identity.repository.AppPermissionRepository;
import com.outingco.identity.repository.RoleRepository;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.access.UserAccessVersionService;
import com.outingco.identity.service.admin.AdminLockoutPolicy;
import com.outingco.identity.service.RoleDeletionService;
import org.springframework.stereotype.Service;

/** T03-6 STUB (tester). */
@Service
public class RoleDeletionServiceImpl implements RoleDeletionService {

    private final RoleRepository roles;
    private final AppPermissionRepository permissions;
    private final StaffUserRepository users;
    private final AdminLockoutPolicy lockoutPolicy;
    private final UserAccessVersionService accessVersions;
    private final UserEventPublisher events;
    private final PermissionChecker permissionChecker;

    public RoleDeletionServiceImpl(RoleRepository roles, AppPermissionRepository permissions, StaffUserRepository users,
            AdminLockoutPolicy lockoutPolicy, UserAccessVersionService accessVersions, UserEventPublisher events,
            PermissionChecker permissionChecker) {
        this.roles = roles;
        this.permissions = permissions;
        this.users = users;
        this.lockoutPolicy = lockoutPolicy;
        this.accessVersions = accessVersions;
        this.events = events;
        this.permissionChecker = permissionChecker;
    }

    @Override
    public RoleDeletionImpactResponse impact(Long roleId) {
        throw new UnsupportedOperationException("T03-6 not implemented");
    }

    @Override
    public void delete(Long roleId) {
        throw new UnsupportedOperationException("T03-6 not implemented");
    }
}
