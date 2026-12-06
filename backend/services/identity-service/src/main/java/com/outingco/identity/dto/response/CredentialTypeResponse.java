package com.outingco.identity.dto.response;

/** T12-1 STUB (tester). */
public record CredentialTypeResponse(Long id, String name, boolean hasExpiry, Integer defaultValidityMonths,
                                     boolean requiresIssuingState, int warningLeadTimeDays, boolean requiredForDriver,
                                     boolean requiredForSupportWorker, boolean requiredForTeamLeader, boolean active) {
}
