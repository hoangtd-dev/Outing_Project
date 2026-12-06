package com.outingco.identity.service.impl;

import com.outingco.common.exception.BusinessRuleException;
import com.outingco.common.exception.NotFoundException;
import com.outingco.common.security.PermissionChecker;
import com.outingco.common.security.session.AuthenticatedUser;
import com.outingco.common.security.session.CurrentUser;
import com.outingco.identity.dto.response.UserStatusResponse;
import com.outingco.identity.entity.LoginAccount;
import com.outingco.identity.entity.SessionEndReason;
import com.outingco.identity.entity.StaffUser;
import com.outingco.identity.repository.LoginAccountRepository;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.AuditRecorder;
import com.outingco.identity.service.UserAdministrationService;
import com.outingco.identity.service.access.UserAccessVersionService;
import com.outingco.identity.service.admin.AdminLockoutPolicy;
import com.outingco.identity.service.admin.UserPermissions;
import com.outingco.identity.service.session.SessionRevocationService;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * S11 (AUTH-27..30). Result order follows GEN-06 / A-52:
 * cannot view staff users, or target missing/deleted -> "not found"; visible but action not granted ->
 * "permission denied"; BR-4 / XF-02.6 / invalid status transition -> blocked with a reason (409), nothing audited.
 * Visibility of a login account follows its user ({@code User / Staff users / View}), see AC-AUTH-23.
 */
@Service
public class UserAdministrationServiceImpl implements UserAdministrationService {

    static final String SELF_DEACTIVATE_MESSAGE = "You cannot deactivate yourself (BR-4)";
    static final String ALREADY_INACTIVE_MESSAGE = "The user is already inactive";
    static final String ALREADY_ACTIVE_MESSAGE = "The user is already active";

    private final StaffUserRepository users;
    private final LoginAccountRepository accounts;
    private final AdminLockoutPolicy lockoutPolicy;
    private final SessionRevocationService revocation;
    private final UserAccessVersionService accessVersions;
    private final PermissionChecker permissionChecker;
    private final AuditRecorder audit;
    private final Clock clock;

    public UserAdministrationServiceImpl(StaffUserRepository users, LoginAccountRepository accounts,
                                         AdminLockoutPolicy lockoutPolicy, SessionRevocationService revocation,
                                         UserAccessVersionService accessVersions, PermissionChecker permissionChecker,
                                         AuditRecorder audit, Clock clock) {
        this.users = users;
        this.accounts = accounts;
        this.lockoutPolicy = lockoutPolicy;
        this.revocation = revocation;
        this.accessVersions = accessVersions;
        this.permissionChecker = permissionChecker;
        this.audit = audit;
        this.clock = clock;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public UserStatusResponse deactivate(Long userId) {
        AuthenticatedUser caller = CurrentUser.require();
        requireCanViewStaffUsers();
        // 404 / 403 decided before taking any lock (non-locking read), so unauthorised calls never serialise others
        requireUserExists(userId);
        permissionChecker.require(UserPermissions.STAFF_USERS_DEACTIVATE);
        lockoutPolicy.lock();
        StaffUser user = users.findByIdForUpdate(userId).orElseThrow(NotFoundException::new);
        if (userId.toString().equals(caller.userId())) {
            throw new BusinessRuleException(SELF_DEACTIVATE_MESSAGE);
        }
        if (!user.isActive()) {
            throw new BusinessRuleException(ALREADY_INACTIVE_MESSAGE);
        }
        lockoutPolicy.checkUserCanStopBeingAdmin(userId);

        user.deactivate();
        revocation.revokeAllForUser(userId, SessionEndReason.USER_DEACTIVATED, caller.userId());
        // Belt and braces with the session events: any token of this user issued so far becomes outdated.
        accessVersions.raise(userId, UserAccessVersionService.USER_DEACTIVATED);
        audit.userDeactivated(userId, caller.userId());
        return new UserStatusResponse(userId, false);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public UserStatusResponse reactivate(Long userId) {
        AuthenticatedUser caller = CurrentUser.require();
        requireCanViewStaffUsers();
        requireUserExists(userId);
        permissionChecker.require(UserPermissions.STAFF_USERS_DEACTIVATE);
        StaffUser user = users.findByIdForUpdate(userId).orElseThrow(NotFoundException::new);
        if (user.isActive()) {
            throw new BusinessRuleException(ALREADY_ACTIVE_MESSAGE);
        }
        // Old sessions stay revoked (AUTH-19, A-204): only new logins work again.
        user.activate();
        audit.userReactivated(userId, caller.userId());
        return new UserStatusResponse(userId, true);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void deleteLoginAccount(Long userId, Long loginAccountId) {
        AuthenticatedUser caller = CurrentUser.require();
        requireCanViewStaffUsers();
        requireUserExists(userId);
        // exists-check (no entity loaded) so the re-read under the locks below is not served from the stale cache
        if (!accounts.existsByIdAndUserId(loginAccountId, userId)) {
            throw new NotFoundException();
        }
        permissionChecker.require(UserPermissions.LOGIN_ACCOUNTS_DELETE);
        lockoutPolicy.lock();
        users.findByIdForUpdate(userId).orElseThrow(NotFoundException::new);
        // re-read under the locks: it may have been deleted meanwhile
        LoginAccount account = accounts.findByIdAndUserId(loginAccountId, userId).orElseThrow(NotFoundException::new);
        lockoutPolicy.checkLoginAccountCanBeDeleted(userId, Long.valueOf(caller.userId()));

        account.markDeleted(caller.userId(), clock.instant());
        // BR-2 / BR-3.1: only sessions opened with this account end, including the caller's own current session.
        revocation.revokeAllForLoginAccount(loginAccountId, SessionEndReason.LOGIN_ACCOUNT_DELETED, caller.userId());
        audit.loginAccountDeleted(account, caller.userId());
    }

    private void requireUserExists(Long userId) {
        if (!users.existsById(userId)) {
            throw new NotFoundException();
        }
    }

    private void requireCanViewStaffUsers() {
        if (!permissionChecker.has(UserPermissions.STAFF_USERS_VIEW)) {
            throw new NotFoundException();
        }
    }
}
