package com.outingco.identity.service.impl;

import com.outingco.common.dto.PageResponse;
import com.outingco.common.security.PermissionChecker;
import com.outingco.identity.dto.request.CreateCredentialTypeRequest;
import com.outingco.identity.dto.request.UpdateCredentialTypeRequest;
import com.outingco.identity.dto.response.CredentialTypeResponse;
import com.outingco.identity.repository.CredentialTypeRepository;
import com.outingco.identity.service.CredentialTypeService;
import java.time.Clock;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/** T12-1 STUB (tester): to be implemented by the developer. */
@Service
public class CredentialTypeServiceImpl implements CredentialTypeService {

    private final CredentialTypeRepository types;
    private final PermissionChecker permissionChecker;
    private final Clock clock;

    public CredentialTypeServiceImpl(CredentialTypeRepository types, PermissionChecker permissionChecker, Clock clock) {
        this.types = types;
        this.permissionChecker = permissionChecker;
        this.clock = clock;
    }

    @Override
    public CredentialTypeResponse create(CreateCredentialTypeRequest request) {
        throw new UnsupportedOperationException("T12-1 not implemented");
    }

    @Override
    public CredentialTypeResponse get(Long id) {
        throw new UnsupportedOperationException("T12-1 not implemented");
    }

    @Override
    public PageResponse<CredentialTypeResponse> list(Pageable pageable) {
        throw new UnsupportedOperationException("T12-1 not implemented");
    }

    @Override
    public PageResponse<CredentialTypeResponse> listSelectable(Pageable pageable) {
        throw new UnsupportedOperationException("T12-1 not implemented");
    }

    @Override
    public CredentialTypeResponse update(Long id, UpdateCredentialTypeRequest request) {
        throw new UnsupportedOperationException("T12-1 not implemented");
    }

    @Override
    public CredentialTypeResponse deactivate(Long id) {
        throw new UnsupportedOperationException("T12-1 not implemented");
    }

    @Override
    public CredentialTypeResponse reactivate(Long id) {
        throw new UnsupportedOperationException("T12-1 not implemented");
    }

    @Override
    public void delete(Long id) {
        throw new UnsupportedOperationException("T12-1 not implemented");
    }
}
