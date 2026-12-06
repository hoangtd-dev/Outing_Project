package com.outingco.identity.service.impl;

import com.outingco.common.exception.NotFoundException;
import com.outingco.common.security.session.AuthenticatedUser;
import com.outingco.identity.dto.response.MeResponse;
import com.outingco.identity.entity.StaffUser;
import com.outingco.identity.mapper.ProfileMapper;
import com.outingco.identity.repository.AppPermissionRepository;
import com.outingco.identity.repository.LoginAccountRepository;
import com.outingco.identity.repository.RoleRepository;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.ProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Needs no permission (A-53, A-54); always reflects current data (AUTH-15). */
@Service
public class ProfileServiceImpl implements ProfileService {

    private final StaffUserRepository users;
    private final RoleRepository roles;
    private final LoginAccountRepository accounts;
    private final AppPermissionRepository permissions;
    private final ProfileMapper mapper;

    public ProfileServiceImpl(StaffUserRepository users, RoleRepository roles, LoginAccountRepository accounts,
                              AppPermissionRepository permissions, ProfileMapper mapper) {
        this.users = users;
        this.roles = roles;
        this.accounts = accounts;
        this.permissions = permissions;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public MeResponse getMyProfile(AuthenticatedUser caller) {
        Long userId = Long.valueOf(caller.userId());
        StaffUser user = users.findById(userId).orElseThrow(NotFoundException::new);
        return mapper.toMe(user,
                roles.findAssignedToUser(userId),
                accounts.findByUserIdOrderByIdAsc(userId),
                Long.valueOf(caller.loginAccountId()),
                permissions.findEffectiveForUser(userId));
    }
}
