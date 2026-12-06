package com.outingco.identity.dto.response;

import java.time.LocalDate;
import java.util.List;

/** T03-8 STUB (tester): Active, non-deleted staff user for pickers of 04, 09, 11, 12, 15 (XF-02.2, A-110, A-327). */
public record EligibleUserResponse(Long id, String firstName, String lastName, String email, LocalDate dateOfBirth,
                                   List<String> effectivePermissions) {
}
