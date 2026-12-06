package com.outingco.identity.service;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.request.CreateRoleRequest;
import com.outingco.identity.dto.request.UpdateRoleRequest;
import com.outingco.identity.dto.response.PermissionResponse;
import com.outingco.identity.dto.response.RoleResponse;
import org.springframework.data.domain.Pageable;

/** T03-5 (UM-06 create/view/list/rename/edit, UM-07 permission list, A-145). Delete role is T03-6. */
public interface RoleService {

    /** Requires Role / Roles & permissions / Create. Duplicate name (trim, case-insensitive, non-deleted) -> BusinessRuleException. */
    RoleResponse create(CreateRoleRequest request);

    /** Requires Role / Roles & permissions / View. Missing or deleted -> NotFoundException. */
    RoleResponse get(Long roleId);

    /** Requires Role / Roles & permissions / View. Non-deleted roles only, paged + sortable. */
    PageResponse<RoleResponse> list(Pageable pageable);

    /** Requires Role / Roles & permissions / Edit. Same uniqueness as create, excluding the role itself. */
    RoleResponse update(Long roleId, UpdateRoleRequest request);

    /** Requires Role / Roles & permissions / View. System-defined, read-only (UM-07). */
    PageResponse<PermissionResponse> listPermissions(Pageable pageable);
}
