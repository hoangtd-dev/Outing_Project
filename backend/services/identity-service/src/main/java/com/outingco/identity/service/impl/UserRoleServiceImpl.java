package com.outingco.identity.service.impl;

import com.outingco.common.security.PermissionChecker;
import com.outingco.identity.messaging.UserEventPublisher;
import com.outingco.identity.repository.RoleRepository;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.AuditRecorder;
import com.outingco.identity.service.UserRoleService;
import com.outingco.identity.service.access.UserAccessVersionService;
import com.outingco.identity.service.admin.AdminLockoutPolicy;
import org.springframework.stereotype.Service;

/** T03-7 STUB (tester). */
@Service
public class UserRoleServiceImpl implements UserRoleService {

    private final StaffUserRepository users;
    private final RoleRepository roles;
    private final AdminLockoutPolicy lockoutPolicy;
    private final UserAccessVersionService accessVersions;
    private final UserEventPublisher events;
    private final PermissionChecker permissionChecker;
    private final AuditRecorder audit;

    public UserRoleServiceImpl(StaffUserRepository users, RoleRepository roles, AdminLockoutPolicy lockoutPolicy,
                               UserAccessVersionService accessVersions, UserEventPublisher events,
                               PermissionChecker permissionChecker, AuditRecorder audit) {
        this.users = users;
        this.roles = roles;
        this.lockoutPolicy = lockoutPolicy;
        this.accessVersions = accessVersions;
        this.events = events;
        this.permissionChecker = permissionChecker;
        this.audit = audit;
    }

    @Override
    public void assign(Long userId, Long roleId) {
        throw new UnsupportedOperationException("T03-7 not implemented");
    }

    @Override
    public void remove(Long userId, Long roleId) {
        throw new UnsupportedOperationException("T03-7 not implemented");
    }
}
