package com.outingco.identity.dto.request;

import java.time.LocalDate;

/** T12-2 STUB (tester): edit credential, same validation as create. */
public record UpdateCredentialRequest(Long credentialTypeId, String number, String issuingState,
                                      String licenceClassNotes, LocalDate issueDate, LocalDate expiryDate) {
}
