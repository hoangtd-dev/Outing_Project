package com.outingco.identity.dto.response;

import com.outingco.identity.service.compliance.ComplianceGapReason;

/** T12-3 STUB (tester): one required credential type not satisfied. */
public record ComplianceGapResponse(Long credentialTypeId, String typeName, ComplianceGapReason reason) {
}
