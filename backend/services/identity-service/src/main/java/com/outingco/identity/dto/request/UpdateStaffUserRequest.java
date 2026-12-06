package com.outingco.identity.dto.request;

import java.time.LocalDate;

/**
 * T03-1 STUB (tester): edit staff user body. Deliberately has no Active field (§2: Active only via
 * Deactivate/Reactivate). Validation annotations to be added by the developer.
 */
public record UpdateStaffUserRequest(String firstName, String lastName, String email, LocalDate dateOfBirth,
                                     String phone) {
}
