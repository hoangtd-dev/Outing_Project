package com.outingco.identity.service;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.request.CreateCredentialTypeRequest;
import com.outingco.identity.dto.request.UpdateCredentialTypeRequest;
import com.outingco.identity.dto.response.CredentialTypeResponse;
import org.springframework.data.domain.Pageable;

/** T12-1 (WS-01, A-320, A-322, A-328). Permissions: Worker / Credential types / C V E X D. */
public interface CredentialTypeService {

    /** Create. Duplicate name (trim, case-insensitive, non-deleted) -> BusinessRuleException. */
    CredentialTypeResponse create(CreateCredentialTypeRequest request);

    /** View. Missing/deleted -> NotFoundException. */
    CredentialTypeResponse get(Long id);

    /** View. All non-deleted types incl. inactive, paged + sortable. */
    PageResponse<CredentialTypeResponse> list(Pageable pageable);

    /** View. Active non-deleted types only: the types selectable for a new credential (GEN-03, AC-WS-18). */
    PageResponse<CredentialTypeResponse> listSelectable(Pageable pageable);

    /** Edit. Same uniqueness as create, excluding itself. */
    CredentialTypeResponse update(Long id, UpdateCredentialTypeRequest request);

    /** Deactivate (A-51). */
    CredentialTypeResponse deactivate(Long id);

    /** Deactivate action is also used to reactivate (A-51). */
    CredentialTypeResponse reactivate(Long id);

    /** Delete = soft delete (GEN-02, XF-03). */
    void delete(Long id);
}
