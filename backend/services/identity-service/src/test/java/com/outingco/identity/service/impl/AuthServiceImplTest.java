package com.outingco.identity.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.outingco.identity.entity.LoginAccount;
import com.outingco.identity.entity.LoginFailureReason;
import com.outingco.identity.entity.LoginMethod;
import com.outingco.identity.entity.StaffUser;
import com.outingco.identity.entity.AuthSession;
import com.outingco.identity.exception.InvalidRefreshTokenException;
import com.outingco.identity.exception.LoginFailedException;
import com.outingco.identity.repository.AuthSessionRepository;
import com.outingco.identity.repository.LoginAccountRepository;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.AuditRecorder;
import com.outingco.identity.service.microsoft.MicrosoftIdTokenVerifier;
import com.outingco.identity.service.session.IssuedSession;
import com.outingco.identity.service.session.SessionIssuer;
import com.outingco.identity.service.session.SessionRevocationService;
import com.outingco.identity.service.session.SessionTokens;
import com.outingco.common.security.token.AccessTokenVerifier;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;

class AuthServiceImplTest {

    private static final String HASH = "hash-of-secret";

    private final LoginAccountRepository accounts = mock(LoginAccountRepository.class);
    private final StaffUserRepository users = mock(StaffUserRepository.class);
    private final SessionIssuer issuer = mock(SessionIssuer.class);
    private final AuthSessionRepository sessions = mock(AuthSessionRepository.class);
    private final SessionRevocationService revocation = mock(SessionRevocationService.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final MicrosoftIdTokenVerifier verifier = mock(MicrosoftIdTokenVerifier.class);
    private final AuditRecorder audit = mock(AuditRecorder.class);
    private AuthServiceImpl service;

    @BeforeEach
    void setUp() {
        PlatformTransactionManager txManager = mock(PlatformTransactionManager.class);
        TransactionStatus status = new SimpleTransactionStatus();
        when(txManager.getTransaction(any())).thenReturn(status);
        when(encoder.encode(anyString())).thenReturn("dummy-hash");
        service = new AuthServiceImpl(accounts, users, sessions, issuer, new SessionTokens(),
                revocation, mock(AccessTokenVerifier.class), encoder, verifier, audit, Clock.systemUTC(), txManager,
                new com.outingco.identity.config.AuthProperties());
    }

    @Test
    void loginEmailIsTrimmedAndLowerCasedButPasswordIsNot() {
        LoginAccount account = localAccount(1L, 10L);
        when(accounts.findByLoginMethodAndLoginEmailNormalized(LoginMethod.LOCAL, "an@x.com")).thenReturn(Optional.of(account));
        when(encoder.matches(" pw ", HASH)).thenReturn(true);
        when(users.findByIdForUpdate(10L)).thenReturn(Optional.of(activeUser()));
        when(accounts.existsById(1L)).thenReturn(true);
        IssuedSession issued = new IssuedSession("t", Instant.now(), "r", "s", Instant.now());
        when(issuer.open(account)).thenReturn(issued);

        assertThat(service.loginLocal("  AN@X.com ", " pw "))
                .isEqualTo(issued);
    }

    @Test
    void unknownEmailStillComparesAgainstDummyHashAndFailsGenerically() {
        when(accounts.findByLoginMethodAndLoginEmailNormalized(any(), anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loginLocal("nobody@x.com", "pw")).isInstanceOf(LoginFailedException.class);
        verify(encoder).matches("pw", "dummy-hash");
        verify(audit).loginFailed(LoginMethod.LOCAL, "nobody@x.com", LoginFailureReason.UNKNOWN_LOGIN);
    }

    @Test
    void wrongPasswordFails() {
        when(accounts.findByLoginMethodAndLoginEmailNormalized(any(), anyString())).thenReturn(Optional.of(localAccount(1L, 10L)));
        when(encoder.matches("bad", HASH)).thenReturn(false);

        assertThatThrownBy(() -> service.loginLocal("an@x.com", "bad")).isInstanceOf(LoginFailedException.class);
        verify(audit).loginFailed(LoginMethod.LOCAL, "an@x.com", LoginFailureReason.WRONG_PASSWORD);
        verify(issuer, never()).open(any());
    }

    @Test
    void inactiveOrDeletedUserFails() {
        when(accounts.findByLoginMethodAndLoginEmailNormalized(any(), anyString())).thenReturn(Optional.of(localAccount(1L, 10L)));
        when(encoder.matches("pw", HASH)).thenReturn(true);
        StaffUser inactive = activeUser();
        inactive.deactivate();
        when(users.findByIdForUpdate(10L)).thenReturn(Optional.of(inactive));
        assertThatThrownBy(() -> service.loginLocal("an@x.com", "pw")).isInstanceOf(LoginFailedException.class);
        verify(audit).loginFailed(LoginMethod.LOCAL, "an@x.com", LoginFailureReason.USER_INACTIVE);

        when(users.findByIdForUpdate(10L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.loginLocal("an@x.com", "pw")).isInstanceOf(LoginFailedException.class);
        verify(audit).loginFailed(LoginMethod.LOCAL, "an@x.com", LoginFailureReason.USER_DELETED);
    }

    @Test
    void missingFieldsFailWithoutLookup() {
        assertThatThrownBy(() -> service.loginLocal(" ", "pw")).isInstanceOf(LoginFailedException.class);
        assertThatThrownBy(() -> service.loginLocal("an@x.com", "")).isInstanceOf(LoginFailedException.class);
        assertThatThrownBy(() -> service.loginLocal(null, null)).isInstanceOf(LoginFailedException.class);
        verify(accounts, never()).findByLoginMethodAndLoginEmailNormalized(any(), anyString());
    }

    @Test
    void microsoftMatchesOnlyByExternalId() {
        LoginAccount account = LoginAccount.microsoft(10L, "a@x.com", "X1");
        ReflectionTestUtils.setField(account, "id", 2L);
        when(verifier.verifyAndGetExternalId("idtoken")).thenReturn(Optional.of("X1"));
        when(accounts.findByLoginMethodAndExternalId(LoginMethod.MICROSOFT, "X1")).thenReturn(Optional.of(account));
        when(users.findByIdForUpdate(10L)).thenReturn(Optional.of(activeUser()));
        when(accounts.existsById(2L)).thenReturn(true);
        when(issuer.open(account)).thenReturn(new IssuedSession("t", Instant.now(), "r", "s", Instant.now()));

        assertThat(service.loginMicrosoft("idtoken").accessToken()).isEqualTo("t");
    }

    @Test
    void microsoftRejectedOrUnmatchedFailsGenerically() {
        when(verifier.verifyAndGetExternalId("bad")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.loginMicrosoft("bad")).isInstanceOf(LoginFailedException.class);
        verify(audit).loginFailed(LoginMethod.MICROSOFT, null, LoginFailureReason.PROVIDER_REJECTED);

        when(verifier.verifyAndGetExternalId("other")).thenReturn(Optional.of("X2"));
        when(accounts.findByLoginMethodAndExternalId(LoginMethod.MICROSOFT, "X2")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.loginMicrosoft("other")).isInstanceOf(LoginFailedException.class);
        verify(audit).loginFailed(LoginMethod.MICROSOFT, null, LoginFailureReason.UNKNOWN_LOGIN);
        verify(users, never()).findByIdForUpdate(anyLong());
    }

    @Test
    void logoutWithoutTokenDoesNothing() {
        service.logout(null, null);
        verify(revocation, never()).endByLogout(any());
    }

    // ---- refresh ---------------------------------------------------------------------------------------------

    private AuthSession openSession(Instant expiresAt) {
        LoginAccount account = localAccount(1L, 10L);
        AuthSession session = new AuthSession(new SessionTokens().hash("refresh-1"), account, Instant.now(), expiresAt);
        when(sessions.findByRefreshTokenHashForUpdate(new SessionTokens().hash("refresh-1"))).thenReturn(Optional.of(session));
        return session;
    }

    @Test
    void refreshOfUsableSessionDelegatesToIssuer() {
        AuthSession session = openSession(Instant.now().plusSeconds(3600));
        when(users.findById(10L)).thenReturn(Optional.of(activeUser()));
        when(accounts.existsById(1L)).thenReturn(true);
        IssuedSession issued = new IssuedSession("t2", Instant.now(), "r2", session.getId(), session.getExpiresAt());
        when(issuer.refresh(session)).thenReturn(issued);

        assertThat(service.refresh("refresh-1")).isSameAs(issued);
    }

    @Test
    void refreshIsRefusedForExpiredRevokedOrInactiveOrDeletedAccount() {
        AuthSession expired = openSession(Instant.now().minusSeconds(1));
        assertThatThrownBy(() -> service.refresh("refresh-1")).isInstanceOf(InvalidRefreshTokenException.class);

        AuthSession revoked = openSession(Instant.now().plusSeconds(3600));
        revoked.end(com.outingco.identity.entity.SessionEndReason.LOGOUT, "10", Instant.now());
        assertThatThrownBy(() -> service.refresh("refresh-1")).isInstanceOf(InvalidRefreshTokenException.class);

        openSession(Instant.now().plusSeconds(3600));
        StaffUser inactive = activeUser();
        inactive.deactivate();
        when(users.findById(10L)).thenReturn(Optional.of(inactive));
        assertThatThrownBy(() -> service.refresh("refresh-1")).isInstanceOf(InvalidRefreshTokenException.class);

        when(users.findById(10L)).thenReturn(Optional.of(activeUser()));
        when(accounts.existsById(1L)).thenReturn(false);
        assertThatThrownBy(() -> service.refresh("refresh-1")).isInstanceOf(InvalidRefreshTokenException.class);

        assertThatThrownBy(() -> service.refresh(" ")).isInstanceOf(InvalidRefreshTokenException.class);
        verify(issuer, never()).refresh(any());
        assertThat(expired).isNotNull();
    }

    @Test
    void reuseOfRotatedRefreshTokenAfterGraceRevokesTheSession() {
        String old = new SessionTokens().hash("old");
        AuthSession session = new AuthSession(old, localAccount(1L, 10L), Instant.now(), Instant.now().plusSeconds(3600));
        session.rotateRefreshToken("new-hash", Instant.now().minusSeconds(60));
        when(sessions.findByRefreshTokenHashForUpdate(old)).thenReturn(Optional.empty());
        when(sessions.findByPreviousRefreshTokenHashForUpdate(old)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> service.refresh("old")).isInstanceOf(InvalidRefreshTokenException.class);
        verify(revocation).revokeForRefreshReuse(session);
    }

    @Test
    void reuseWithinGraceIsRefusedWithoutRevoking() {
        String old = new SessionTokens().hash("old");
        AuthSession session = new AuthSession(old, localAccount(1L, 10L), Instant.now(), Instant.now().plusSeconds(3600));
        session.rotateRefreshToken("new-hash", Instant.now().minusSeconds(2));
        when(sessions.findByRefreshTokenHashForUpdate(old)).thenReturn(Optional.empty());
        when(sessions.findByPreviousRefreshTokenHashForUpdate(old)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> service.refresh("old")).isInstanceOf(InvalidRefreshTokenException.class);
        verify(revocation, never()).revokeForRefreshReuse(any());
    }

    @Test
    void refreshWithDatabaseDownIsServiceUnavailable() {
        when(sessions.findByRefreshTokenHashForUpdate(anyString()))
                .thenThrow(new org.springframework.dao.DataAccessResourceFailureException("down"));
        assertThatThrownBy(() -> service.refresh("refresh-1"))
                .isInstanceOf(com.outingco.common.exception.ServiceUnavailableException.class);
    }

    private static LoginAccount localAccount(Long id, Long userId) {
        LoginAccount account = LoginAccount.local(userId, "an@x.com", HASH);
        ReflectionTestUtils.setField(account, "id", id);
        return account;
    }

    private static StaffUser activeUser() {
        return new StaffUser("An", "Nguyen", "an@x.com");
    }

}
