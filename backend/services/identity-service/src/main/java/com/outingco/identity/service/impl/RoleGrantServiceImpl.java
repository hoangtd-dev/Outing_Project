package com.outingco.identity.service.impl;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.response.PermissionResponse;
import org.springframework.data.domain.Pageable;
import com.outingco.common.security.PermissionChecker;
import com.outingco.identity.messaging.UserEventPublisher;
import com.outingco.identity.repository.AppPermissionRepository;
import com.outingco.identity.repository.RoleRepository;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.access.UserAccessVersionService;
import com.outingco.identity.service.admin.AdminLockoutPolicy;
import com.outingco.identity.service.RoleGrantService;
import org.springframework.stereotype.Service;

/** T03-6 STUB (tester). */
@Service
public class RoleGrantServiceImpl implements RoleGrantService {

    private final RoleRepository roles;
    private final AppPermissionRepository permissions;
    private final StaffUserRepository users;
    private final AdminLockoutPolicy lockoutPolicy;
    private final UserAccessVersionService accessVersions;
    private final UserEventPublisher events;
    private final PermissionChecker permissionChecker;

    public RoleGrantServiceImpl(RoleRepository roles, AppPermissionRepository permissions, StaffUserRepository users,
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
    public PageResponse<PermissionResponse> listGranted(Long roleId, Pageable pageable) {
        throw new UnsupportedOperationException("T03-6 not implemented");
    }

    @Override
    public void grant(Long roleId, Long permissionId) {
        throw new UnsupportedOperationException("T03-6 not implemented");
    }

    @Override
    public void revoke(Long roleId, Long permissionId) {
        throw new UnsupportedOperationException("T03-6 not implemented");
    }
}
