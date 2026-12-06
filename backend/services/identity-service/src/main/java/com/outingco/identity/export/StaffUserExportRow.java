package com.outingco.identity.export;

import java.time.LocalDate;
import java.util.List;

/** One staff user row of the EX-07 migration dataset (T16-9). Never carries a password or hash. */
public record StaffUserExportRow(Long id, String firstName, String lastName, String email, String phone,
                                 LocalDate dateOfBirth, boolean active, String payrollEmployeeId,
                                 List<String> roles, boolean deleted) {
}
