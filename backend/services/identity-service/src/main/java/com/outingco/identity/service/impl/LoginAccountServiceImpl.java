package com.outingco.identity.service.impl;

import com.outingco.common.dto.PageResponse;
import com.outingco.common.security.PermissionChecker;
import com.outingco.identity.dto.request.CreateLoginAccountRequest;
import com.outingco.identity.dto.response.LoginAccountResponse;
import com.outingco.identity.repository.LoginAccountRepository;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.LoginAccountService;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** T03-4 STUB (tester): to be implemented by the developer. */
@Service
public class LoginAccountServiceImpl implements LoginAccountService {

    private final LoginAccountRepository accounts;
    private final StaffUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final PermissionChecker permissionChecker;

    public LoginAccountServiceImpl(LoginAccountRepository accounts, StaffUserRepository users,
                                   PasswordEncoder passwordEncoder, PermissionChecker permissionChecker) {
        this.accounts = accounts;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.permissionChecker = permissionChecker;
    }

    @Override
    public LoginAccountResponse create(Long userId, CreateLoginAccountRequest request) {
        throw new UnsupportedOperationException("T03-4 not implemented");
    }

    @Override
    public LoginAccountResponse get(Long userId, Long loginAccountId) {
        throw new UnsupportedOperationException("T03-4 not implemented");
    }

    @Override
    public PageResponse<LoginAccountResponse> list(Long userId, Pageable pageable) {
        throw new UnsupportedOperationException("T03-4 not implemented");
    }
}
