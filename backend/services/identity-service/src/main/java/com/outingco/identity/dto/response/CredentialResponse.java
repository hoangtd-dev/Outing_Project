package com.outingco.identity.dto.response;

import java.time.Instant;
import java.time.LocalDate;

/** T12-2 STUB (tester). {@code number} is null when the viewer may not see it (A-324). */
public record CredentialResponse(Long id, Long staffUserId, Long credentialTypeId, String typeName, String number,
                                 String issuingState, String licenceClassNotes, LocalDate issueDate,
                                 LocalDate expiryDate, String status, String verifiedBy, Instant verifiedAt,
                                 String verificationMethod, String revokedBy, Instant revokedAt,
                                 String revocationReason) {
}
