package com.outingco.identity.dto.request;

/**
 * T12-1 STUB (tester): create credential type (12 §3.1). Developer adds validation: name required (not blank after
 * trim), <= 100; defaultValidityMonths 1..120 (optional); warningLeadTimeDays 0..365. Null hasExpiry -> true,
 * null warningLeadTimeDays -> 30 (A-322), null flags -> false.
 */
public record CreateCredentialTypeRequest(String name, Boolean hasExpiry, Integer defaultValidityMonths,
                                          Boolean requiresIssuingState, Integer warningLeadTimeDays,
                                          Boolean requiredForDriver, Boolean requiredForSupportWorker,
                                          Boolean requiredForTeamLeader) {
}
