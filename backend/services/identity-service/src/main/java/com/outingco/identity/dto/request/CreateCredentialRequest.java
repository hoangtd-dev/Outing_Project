package com.outingco.identity.dto.request;

import java.time.LocalDate;

/**
 * T12-2 STUB (tester): create credential (12 §3.2). Developer adds validation: credentialTypeId required; number
 * required (non-blank after trim) <= 50; issuingState one of NSW..NT; licenceClassNotes <= 100.
 * Cross-field checks (state required by type, expiry required by type, expiry >= issue, issue not in future) -> 400.
 */
public record CreateCredentialRequest(Long credentialTypeId, String number, String issuingState,
                                      String licenceClassNotes, LocalDate issueDate, LocalDate expiryDate) {
}
