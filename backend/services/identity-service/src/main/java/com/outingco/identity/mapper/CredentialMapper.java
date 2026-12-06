package com.outingco.identity.mapper;

import com.outingco.identity.dto.response.CredentialResponse;
import com.outingco.identity.entity.Credential;
import org.springframework.stereotype.Component;

/** T12-2 STUB (tester): masking mapper (A-324). Number shown only when {@code revealNumber}. */
@Component
public class CredentialMapper {

    public CredentialResponse toResponse(Credential credential, boolean revealNumber) {
        throw new UnsupportedOperationException("T12-2 not implemented");
    }
}
