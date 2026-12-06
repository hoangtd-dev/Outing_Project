package com.outingco.identity.dto.response;

import com.outingco.identity.service.compliance.ComplianceKind;
import java.time.LocalDate;
import java.util.List;

/**
 * T12-3 STUB (tester): result of "is user U compliant for kind K on local date D [+ children flag]".
 * warnings: non-blocking codes, e.g. {@code UNDER_18_ON_SESSION_DATE} (WS-04.3, A-327).
 */
public record ComplianceResponse(Long userId, ComplianceKind kind, LocalDate date, boolean compliant,
                                 List<ComplianceGapResponse> gaps, List<String> warnings) {
}
