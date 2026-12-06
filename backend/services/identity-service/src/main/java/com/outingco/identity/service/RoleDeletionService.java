package com.outingco.identity.service;

import com.outingco.identity.dto.response.RoleDeletionImpactResponse;

/** T03-6 STUB (tester): UM-06 delete role, XF-02.6, XF-02.7. */
public interface RoleDeletionService {

    /** Requires Role / Roles & permissions / View: users currently assigned the role (warning, AC-UM-18). */
    RoleDeletionImpactResponse impact(Long roleId);

    /** Requires Role / Roles & permissions / Delete. Soft delete; blocked when it would leave no Admin. */
    void delete(Long roleId);
}
