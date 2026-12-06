package com.outingco.identity.service;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.response.PermissionResponse;
import org.springframework.data.domain.Pageable;

/** T03-6 STUB (tester): UM-08 grant/remove permission on a role, XF-02.6, XF-02.7. */
public interface RoleGrantService {

    /** Requires Role / Roles & permissions / View. */
    PageResponse<PermissionResponse> listGranted(Long roleId, Pageable pageable);

    /** Requires Role / Roles & permissions / Grant. Already granted -> BusinessRuleException (AC-UM-20). */
    void grant(Long roleId, Long permissionId);

    /** Requires Role / Roles & permissions / Grant. Blocked when it would leave no Admin (AC-UM-28). */
    void revoke(Long roleId, Long permissionId);
}
