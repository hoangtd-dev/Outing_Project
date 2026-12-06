package com.outingco.identity.dto.response;

/** T03-6 STUB (tester): warning shown before deleting a role (XF-02.7): number of users the role is assigned to. */
public record RoleDeletionImpactResponse(Long roleId, long affectedUserCount) {
}
