package com.outingco.identity.service.impl;

import com.outingco.common.dto.PageResponse;
import com.outingco.common.security.PermissionChecker;
import com.outingco.identity.dto.request.CreateRoleRequest;
import com.outingco.identity.dto.request.UpdateRoleRequest;
import com.outingco.identity.dto.response.PermissionResponse;
import com.outingco.identity.dto.response.RoleResponse;
import com.outingco.identity.repository.AppPermissionRepository;
import com.outingco.identity.repository.RoleRepository;
import com.outingco.identity.service.RoleService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/** T03-5 STUB (tester): to be implemented by the developer. */
@Service
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roles;
    private final AppPermissionRepository permissions;
    private final PermissionChecker permissionChecker;

    public RoleServiceImpl(RoleRepository roles, AppPermissionRepository permissions, PermissionChecker permissionChecker) {
        this.roles = roles;
        this.permissions = permissions;
        this.permissionChecker = permissionChecker;
    }

    @Override
    public RoleResponse create(CreateRoleRequest request) {
        throw new UnsupportedOperationException("T03-5 not implemented");
    }

    @Override
    public RoleResponse get(Long roleId) {
        throw new UnsupportedOperationException("T03-5 not implemented");
    }

    @Override
    public PageResponse<RoleResponse> list(Pageable pageable) {
        throw new UnsupportedOperationException("T03-5 not implemented");
    }

    @Override
    public RoleResponse update(Long roleId, UpdateRoleRequest request) {
        throw new UnsupportedOperationException("T03-5 not implemented");
    }

    @Override
    public PageResponse<PermissionResponse> listPermissions(Pageable pageable) {
        throw new UnsupportedOperationException("T03-5 not implemented");
    }
}
