package com.outingco.identity.dto.request;

/** T12-1 STUB (tester): edit credential type; same fields and validation as create. */
public record UpdateCredentialTypeRequest(String name, Boolean hasExpiry, Integer defaultValidityMonths,
                                          Boolean requiresIssuingState, Integer warningLeadTimeDays,
                                          Boolean requiredForDriver, Boolean requiredForSupportWorker,
                                          Boolean requiredForTeamLeader) {
}
