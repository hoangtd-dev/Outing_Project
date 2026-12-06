package com.outingco.identity.export;

import java.time.Instant;
import java.time.LocalDate;

/** One credential row of the EX-03 credential dataset (T16-4). Compliance flags are per kind as of today. */
public record CredentialExportRow(Long staffUserId, String staffName, Long credentialId, String typeName,
                                  String number, String issuingState, LocalDate issueDate, LocalDate expiryDate,
                                  String verificationStatus, String verifiedBy, Instant verifiedAt,
                                  String verificationMethod, Instant revokedAt, String revocationReason,
                                  boolean compliantDriverToday, boolean compliantSupportWorkerToday,
                                  boolean compliantTeamLeaderToday) {
}
