package com.outingco.identity.service;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.request.CreateStaffUserRequest;
import com.outingco.identity.dto.request.UpdateStaffUserRequest;
import com.outingco.identity.dto.response.StaffUserResponse;
import org.springframework.data.domain.Pageable;

/** T03-1 (UM-01 create/view/list/edit, UM-02). */
public interface StaffUserService {

    StaffUserResponse create(CreateStaffUserRequest request);

    StaffUserResponse get(Long userId);

    PageResponse<StaffUserResponse> list(Pageable pageable);

    StaffUserResponse update(Long userId, UpdateStaffUserRequest request);
}
