package com.outingco.identity.service;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.request.CreateCredentialRequest;
import com.outingco.identity.dto.request.RevokeCredentialRequest;
import com.outingco.identity.dto.request.UpdateCredentialRequest;
import com.outingco.identity.dto.request.VerifyCredentialRequest;
import com.outingco.identity.dto.response.CredentialResponse;
import org.springframework.data.domain.Pageable;

/**
 * T12-2 (WS-02, WS-03, WS-07, §4, A-321, A-324, A-325). Permissions: Worker / Credentials / Create, View, Edit,
 * Delete, Verify. Without View on another user's credentials -> NotFoundException (GEN-06); viewable but action not
 * granted -> PermissionDeniedException.
 */
public interface CredentialService {

    CredentialResponse create(Long staffUserId, CreateCredentialRequest request);

    PageResponse<CredentialResponse> listForUser(Long staffUserId, Pageable pageable);

    CredentialResponse get(Long id);

    CredentialResponse update(Long id, UpdateCredentialRequest request);

    CredentialResponse verify(Long id, VerifyCredentialRequest request);

    CredentialResponse revoke(Long id, RevokeCredentialRequest request);

    void delete(Long id);

    /** WS-07: own credentials, read only, numbers included; no permission needed. */
    PageResponse<CredentialResponse> listOwn(Pageable pageable);
}
