package com.outingco.identity.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.outingco.common.exception.BusinessRuleException;
import com.outingco.common.exception.NotFoundException;
import com.outingco.common.exception.PermissionDeniedException;
import com.outingco.common.security.AuthorityPermissionChecker;
import com.outingco.common.security.Permission;
import com.outingco.common.security.session.AuthenticatedUser;
import com.outingco.identity.entity.LoginAccount;
import com.outingco.identity.entity.SessionEndReason;
import com.outingco.identity.entity.StaffUser;
import com.outingco.identity.repository.LoginAccountRepository;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.AuditRecorder;
import com.outingco.identity.service.admin.AdminLockoutPolicy;
import com.outingco.identity.service.admin.UserPermissions;
import com.outingco.identity.service.access.UserAccessVersionService;
import com.outingco.identity.service.session.SessionRevocationService;
import java.time.Clock;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.STRICT_STUBS)
class UserAdministrationServiceImplTest {

    private static final Long ACTOR = 1L;
    private static final Long TARGET = 2L;

    @Mock private StaffUserRepository users;
    @Mock private LoginAccountRepository accounts;
    @Mock private AdminLockoutPolicy lockout;
    @Mock private SessionRevocationService revocation;
    @Mock private AuditRecorder audit;
    @Mock private UserAccessVersionService accessVersions;
    private UserAdministrationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserAdministrationServiceImpl(users, accounts, lockout, revocation, accessVersions,
                new AuthorityPermissionChecker(), audit, Clock.systemUTC());
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void cannotViewStaffUsersMeansNotFound() {
        signInWith(UserPermissions.STAFF_USERS_DEACTIVATE);
        assertThatThrownBy(() -> service.deactivate(TARGET)).isInstanceOf(NotFoundException.class);
        verifyNoInteractions(users);
    }

    @Test
    void missingOrDeletedUserIsNotFound() {
        signInWith(UserPermissions.STAFF_USERS_VIEW, UserPermissions.STAFF_USERS_DEACTIVATE,
                UserPermissions.LOGIN_ACCOUNTS_DELETE);
        when(users.existsById(TARGET)).thenReturn(false);
        assertThatThrownBy(() -> service.deactivate(TARGET)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service.reactivate(TARGET)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service.deleteLoginAccount(TARGET, 5L)).isInstanceOf(NotFoundException.class);
        verify(users, never()).findByIdForUpdate(any());
        verifyNoInteractions(lockout);
    }

    @Test
    void missingUserWithoutActionPermissionIsStillNotFound() {
        signInWith(UserPermissions.STAFF_USERS_VIEW);
        when(users.existsById(TARGET)).thenReturn(false);
        assertThatThrownBy(() -> service.deactivate(TARGET)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service.reactivate(TARGET)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service.deleteLoginAccount(TARGET, 5L)).isInstanceOf(NotFoundException.class);
        verify(users, never()).findByIdForUpdate(any());
        verifyNoInteractions(lockout);
    }

    @Test
    void visibleButNoDeactivatePermissionIsDenied() {
        signInWith(UserPermissions.STAFF_USERS_VIEW);
        when(users.existsById(TARGET)).thenReturn(true);
        assertThatThrownBy(() -> service.deactivate(TARGET)).isInstanceOf(PermissionDeniedException.class);
        assertThatThrownBy(() -> service.reactivate(TARGET)).isInstanceOf(PermissionDeniedException.class);
        verify(users, never()).findByIdForUpdate(any());
        verifyNoInteractions(lockout);
    }

    @Test
    void selfDeactivateIsBlocked() {
        signInWith(UserPermissions.STAFF_USERS_VIEW, UserPermissions.STAFF_USERS_DEACTIVATE);
        when(users.findByIdForUpdate(ACTOR)).thenReturn(Optional.of(user()));
        when(users.existsById(ACTOR)).thenReturn(true);
        assertThatThrownBy(() -> service.deactivate(ACTOR)).isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("BR-4");
    }

    @Test
    void invalidTransitionsAreBlockedWithoutAudit() {
        signInWith(UserPermissions.STAFF_USERS_VIEW, UserPermissions.STAFF_USERS_DEACTIVATE);
        StaffUser inactive = user();
        inactive.deactivate();
        when(users.findByIdForUpdate(TARGET)).thenReturn(Optional.of(inactive));
        when(users.existsById(TARGET)).thenReturn(true);
        assertThatThrownBy(() -> service.deactivate(TARGET)).hasMessage(UserAdministrationServiceImpl.ALREADY_INACTIVE_MESSAGE);

        when(users.findByIdForUpdate(TARGET)).thenReturn(Optional.of(user()));

        when(users.existsById(TARGET)).thenReturn(true);
        assertThatThrownBy(() -> service.reactivate(TARGET)).hasMessage(UserAdministrationServiceImpl.ALREADY_ACTIVE_MESSAGE);
        verifyNoInteractions(audit);
    }

    @Test
    void lastAdminIsBlocked() {
        signInWith(UserPermissions.STAFF_USERS_VIEW, UserPermissions.STAFF_USERS_DEACTIVATE);
        when(users.findByIdForUpdate(TARGET)).thenReturn(Optional.of(user()));
        when(users.existsById(TARGET)).thenReturn(true);
        doThrow(new BusinessRuleException("last admin")).when(lockout).checkUserCanStopBeingAdmin(TARGET);
        assertThatThrownBy(() -> service.deactivate(TARGET)).isInstanceOf(BusinessRuleException.class);
        verify(revocation, never()).revokeAllForUser(any(), any(), any());
    }

    @Test
    void deactivateLocksThenRevokesAllSessionsAndAudits() {
        signInWith(UserPermissions.STAFF_USERS_VIEW, UserPermissions.STAFF_USERS_DEACTIVATE);
        StaffUser target = user();
        when(users.findByIdForUpdate(TARGET)).thenReturn(Optional.of(target));
        when(users.existsById(TARGET)).thenReturn(true);

        assertThat(service.deactivate(TARGET).active()).isFalse();
        assertThat(target.isActive()).isFalse();
        verify(lockout).lock();
        verify(revocation).revokeAllForUser(TARGET, SessionEndReason.USER_DEACTIVATED, "1");
        verify(accessVersions).raise(TARGET, UserAccessVersionService.USER_DEACTIVATED);
        verify(audit).userDeactivated(TARGET, "1");
    }

    @Test
    void reactivateDoesNotRestoreSessions() {
        signInWith(UserPermissions.STAFF_USERS_VIEW, UserPermissions.STAFF_USERS_DEACTIVATE);
        StaffUser target = user();
        target.deactivate();
        when(users.findByIdForUpdate(TARGET)).thenReturn(Optional.of(target));
        when(users.existsById(TARGET)).thenReturn(true);

        assertThat(service.reactivate(TARGET).active()).isTrue();
        verifyNoInteractions(revocation);
        verify(audit).userReactivated(TARGET, "1");
    }

    @Test
    void deleteLoginAccountNeedsDeletePermission() {
        signInWith(UserPermissions.STAFF_USERS_VIEW);
        when(users.existsById(TARGET)).thenReturn(true);
        when(accounts.existsByIdAndUserId(5L, TARGET)).thenReturn(true);
        assertThatThrownBy(() -> service.deleteLoginAccount(TARGET, 5L)).isInstanceOf(PermissionDeniedException.class);
        verify(users, never()).findByIdForUpdate(any());
        verifyNoInteractions(lockout);
    }

    @Test
    void deleteLoginAccountRevokesOnlyThatAccountsSessions() {
        signInWith(UserPermissions.STAFF_USERS_VIEW, UserPermissions.LOGIN_ACCOUNTS_DELETE);
        LoginAccount account = LoginAccount.local(TARGET, "b@x.com", "h");
        when(users.findByIdForUpdate(TARGET)).thenReturn(Optional.of(user()));
        when(users.existsById(TARGET)).thenReturn(true);
        when(accounts.existsByIdAndUserId(5L, TARGET)).thenReturn(true);
        when(accounts.findByIdAndUserId(5L, TARGET)).thenReturn(Optional.of(account));

        service.deleteLoginAccount(TARGET, 5L);

        assertThat(account.isDeleted()).isTrue();
        verify(lockout).checkLoginAccountCanBeDeleted(TARGET, ACTOR);
        verify(revocation).revokeAllForLoginAccount(5L, SessionEndReason.LOGIN_ACCOUNT_DELETED, "1");
        verify(audit).loginAccountDeleted(account, "1");
    }

    private static StaffUser user() {
        return new StaffUser("B", "User", "b@x.com");
    }

    private static void signInWith(Permission... permissions) {
        Set<String> authorities = Arrays.stream(permissions).map(Permission::toAuthority).collect(Collectors.toSet());
        var principal = new AuthenticatedUser(ACTOR.toString(), "11", "s", authorities);
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                principal, null, authorities.stream().map(SimpleGrantedAuthority::new).toList()));
    }
}
