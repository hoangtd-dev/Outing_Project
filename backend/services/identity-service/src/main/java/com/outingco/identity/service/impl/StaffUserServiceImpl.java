package com.outingco.identity.service.impl;

import com.outingco.common.dto.PageResponse;
import com.outingco.common.security.PermissionChecker;
import com.outingco.identity.dto.request.CreateStaffUserRequest;
import com.outingco.identity.dto.request.UpdateStaffUserRequest;
import com.outingco.identity.dto.response.StaffUserResponse;
import com.outingco.identity.messaging.UserEventPublisher;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.StaffUserService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/** T03-1 STUB (tester): to be implemented by the developer. */
@Service
public class StaffUserServiceImpl implements StaffUserService {

    private final StaffUserRepository users;
    private final UserEventPublisher events;
    private final PermissionChecker permissionChecker;

    public StaffUserServiceImpl(StaffUserRepository users, UserEventPublisher events,
                                PermissionChecker permissionChecker) {
        this.users = users;
        this.events = events;
        this.permissionChecker = permissionChecker;
    }

    @Override
    public StaffUserResponse create(CreateStaffUserRequest request) {
        throw new UnsupportedOperationException("T03-1 not implemented");
    }

    @Override
    public StaffUserResponse get(Long userId) {
        throw new UnsupportedOperationException("T03-1 not implemented");
    }

    @Override
    public PageResponse<StaffUserResponse> list(Pageable pageable) {
        throw new UnsupportedOperationException("T03-1 not implemented");
    }

    @Override
    public StaffUserResponse update(Long userId, UpdateStaffUserRequest request) {
        throw new UnsupportedOperationException("T03-1 not implemented");
    }
}
