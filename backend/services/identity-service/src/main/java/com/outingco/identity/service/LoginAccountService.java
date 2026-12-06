package com.outingco.identity.service;

import com.outingco.common.dto.PageResponse;
import com.outingco.identity.dto.request.CreateLoginAccountRequest;
import com.outingco.identity.dto.response.LoginAccountResponse;
import org.springframework.data.domain.Pageable;

/** T03-4 (UM-04 create, view, list). */
public interface LoginAccountService {

    LoginAccountResponse create(Long userId, CreateLoginAccountRequest request);

    LoginAccountResponse get(Long userId, Long loginAccountId);

    PageResponse<LoginAccountResponse> list(Long userId, Pageable pageable);
}
