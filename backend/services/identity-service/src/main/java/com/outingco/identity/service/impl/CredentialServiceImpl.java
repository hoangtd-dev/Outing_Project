package com.outingco.identity.service.impl;

import com.outingco.common.dto.PageResponse;
import com.outingco.common.security.PermissionChecker;
import com.outingco.identity.dto.request.CreateCredentialRequest;
import com.outingco.identity.dto.request.RevokeCredentialRequest;
import com.outingco.identity.dto.request.UpdateCredentialRequest;
import com.outingco.identity.dto.request.VerifyCredentialRequest;
import com.outingco.identity.dto.response.CredentialResponse;
import com.outingco.identity.mapper.CredentialMapper;
import com.outingco.identity.messaging.CredentialEventPublisher;
import com.outingco.identity.repository.CredentialRepository;
import com.outingco.identity.repository.CredentialTypeRepository;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.CredentialService;
import java.time.Clock;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/** T12-2 STUB (tester): to be implemented by the developer. "Today" = organisation timezone date from the clock. */
@Service
public class CredentialServiceImpl implements CredentialService {

    private final CredentialRepository credentials;
    private final CredentialTypeRepository types;
    private final StaffUserRepository users;
    private final CredentialMapper mapper;
    private final CredentialEventPublisher events;
    private final PermissionChecker permissionChecker;
    private final Clock clock;

    public CredentialServiceImpl(CredentialRepository credentials, CredentialTypeRepository types,
                                 StaffUserRepository users, CredentialMapper mapper, CredentialEventPublisher events,
                                 PermissionChecker permissionChecker, Clock clock) {
        this.credentials = credentials;
        this.types = types;
        this.users = users;
        this.mapper = mapper;
        this.events = events;
        this.permissionChecker = permissionChecker;
        this.clock = clock;
    }

    @Override public CredentialResponse create(Long staffUserId, CreateCredentialRequest request) { throw todo(); }
    @Override public PageResponse<CredentialResponse> listForUser(Long staffUserId, Pageable pageable) { throw todo(); }
    @Override public CredentialResponse get(Long id) { throw todo(); }
    @Override public CredentialResponse update(Long id, UpdateCredentialRequest request) { throw todo(); }
    @Override public CredentialResponse verify(Long id, VerifyCredentialRequest request) { throw todo(); }
    @Override public CredentialResponse revoke(Long id, RevokeCredentialRequest request) { throw todo(); }
    @Override public void delete(Long id) { throw todo(); }
    @Override public PageResponse<CredentialResponse> listOwn(Pageable pageable) { throw todo(); }

    private static UnsupportedOperationException todo() {
        return new UnsupportedOperationException("T12-2 not implemented");
    }
}
