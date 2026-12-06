package com.outingco.identity.service;

import com.outingco.identity.dto.response.DeactivationImpactResponse;

/** T03-9 STUB (tester): XF-02.3 warning before deactivating a case manager. */
public interface StaffUserImpactService {

    /** Requires User / Staff users / View (else not found). */
    DeactivationImpactResponse deactivationImpact(Long userId);
}
