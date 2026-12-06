package com.outingco.identity.service.compliance;

import com.outingco.identity.dto.response.ComplianceResponse;
import com.outingco.identity.repository.CredentialRepository;
import com.outingco.identity.repository.CredentialTypeRepository;
import com.outingco.identity.repository.StaffUserRepository;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

/**
 * T12-3 STUB (tester): WS-04, WS-04.1..04.3, BR-WS-1.
 * Required types = Active, non-deleted types flagged for the kind, plus the WWCC type (identified by
 * {@link #WWCC_NAME_NORMALIZED}) when childrenAttending is true. A type is satisfied when the user holds a
 * credential valid on {@code localDate} ({@link com.outingco.identity.entity.Credential#isValidOn}). Missing or
 * deleted user -> NotFoundException. Under 18 on localDate (DOB set) -> warning {@link #UNDER_18_WARNING}.
 */
@Service
public class ComplianceEvaluator {

    public static final String WWCC_NAME_NORMALIZED = "working with children check";
    public static final String UNDER_18_WARNING = "UNDER_18_ON_SESSION_DATE";

    private final StaffUserRepository users;
    private final CredentialTypeRepository types;
    private final CredentialRepository credentials;

    public ComplianceEvaluator(StaffUserRepository users, CredentialTypeRepository types,
                               CredentialRepository credentials) {
        this.users = users;
        this.types = types;
        this.credentials = credentials;
    }

    public ComplianceResponse evaluate(Long userId, ComplianceKind kind, LocalDate localDate,
                                       boolean childrenAttending) {
        throw new UnsupportedOperationException("T12-3 not implemented");
    }
}
