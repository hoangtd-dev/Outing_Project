package com.outingco.identity.dto.response;

import java.time.Instant;
import java.time.LocalDate;

/** T03-1 STUB (tester): staff user detail/list item (no password, BR-1). */
public record StaffUserResponse(Long id, String firstName, String lastName, String email, LocalDate dateOfBirth,
                                String phone, boolean active, Instant createdAt, String createdBy,
                                Instant updatedAt, String updatedBy) {
}
