package com.outingco.identity.dto.request;

import java.time.LocalDate;

/** T03-1 STUB (tester): create staff user body (file 03 §3.1). Validation annotations to be added by the developer. */
public record CreateStaffUserRequest(String firstName, String lastName, String email, LocalDate dateOfBirth,
                                     String phone) {
}
