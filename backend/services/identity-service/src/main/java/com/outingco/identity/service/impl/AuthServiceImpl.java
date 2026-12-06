package com.outingco.identity.service.impl;

import com.outingco.common.exception.ServiceUnavailableException;
import com.outingco.common.security.token.AccessTokenVerifier;
import com.outingco.common.security.token.InvalidAccessTokenException;
import com.outingco.identity.entity.AuthSession;
import com.outingco.identity.entity.EmailAddresses;
import com.outingco.identity.entity.LoginAccount;
import com.outingco.identity.entity.LoginFailureReason;
import com.outingco.identity.entity.LoginMethod;
import com.outingco.identity.entity.StaffUser;
import com.outingco.identity.exception.InvalidRefreshTokenException;
import com.outingco.identity.exception.LoginFailedException;
import com.outingco.identity.repository.AuthSessionRepository;
import com.outingco.identity.repository.LoginAccountRepository;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.AuditRecorder;
import com.outingco.identity.service.AuthService;
import com.outingco.identity.service.microsoft.MicrosoftIdTokenVerifier;
import com.outingco.identity.service.session.IssuedSession;
import com.outingco.identity.service.session.SessionIssuer;
import com.outingco.identity.service.session.SessionRevocationService;
import com.outingco.identity.service.session.SessionTokens;
import com.outingco.identity.config.AuthProperties;
import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Login/refresh/logout. Each login attempt runs in one READ COMMITTED transaction that also writes its audit record; the
 * failure is thrown only after commit so the failure audit is kept. Calls to Microsoft happen outside any transaction.
 *
 * <p>Timing (AUTH-10, A-209): a password hash comparison is always performed, against a dummy hash when no Local
 * account matches, so "unknown email" and "wrong password" cost the same.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final LoginAccountRepository accounts;
    private final StaffUserRepository users;
    private final AuthSessionRepository sessions;
    private final SessionIssuer sessionIssuer;
    private final SessionTokens tokens;
    private final SessionRevocationService revocation;
    private final AccessTokenVerifier accessTokenVerifier;
    private final PasswordEncoder passwordEncoder;
    private final MicrosoftIdTokenVerifier microsoftVerifier;
    private final AuditRecorder audit;
    private final Clock clock;
    private final TransactionTemplate loginTransaction;
    private final String dummyPasswordHash;
    private final Duration refreshReuseGrace;

    public AuthServiceImpl(LoginAccountRepository accounts, StaffUserRepository users, AuthSessionRepository sessions,
                           SessionIssuer sessionIssuer, SessionTokens tokens, SessionRevocationService revocation,
                           AccessTokenVerifier accessTokenVerifier, PasswordEncoder passwordEncoder,
                           MicrosoftIdTokenVerifier microsoftVerifier, AuditRecorder audit, Clock clock,
                           PlatformTransactionManager transactionManager, AuthProperties properties) {
        this.refreshReuseGrace = properties.getJwt().getRefreshReuseGrace();
        this.accounts = accounts;
        this.users = users;
        this.sessions = sessions;
        this.sessionIssuer = sessionIssuer;
        this.tokens = tokens;
        this.revocation = revocation;
        this.accessTokenVerifier = accessTokenVerifier;
        this.passwordEncoder = passwordEncoder;
        this.microsoftVerifier = microsoftVerifier;
        this.audit = audit;
        this.clock = clock;
        this.loginTransaction = new TransactionTemplate(transactionManager);
        this.loginTransaction.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
        this.dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Override
    public IssuedSession loginLocal(String loginEmail, String password) {
        LoginOutcome outcome = loginTransaction.execute(status -> attemptLocal(loginEmail, password));
        return outcome.resultOrThrow();
    }

    @Override
    public IssuedSession loginMicrosoft(String idToken) {
        Optional<String> externalId = microsoftVerifier.verifyAndGetExternalId(idToken);
        LoginOutcome outcome = loginTransaction.execute(status -> attemptMicrosoft(externalId));
        return outcome.resultOrThrow();
    }

    @Override
    public IssuedSession refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }
        IssuedSession issued;
        try {
            issued = loginTransaction.execute(status -> attemptRefresh(tokens.hash(refreshToken)));
        } catch (DataAccessException | TransactionException ex) {
            throw new ServiceUnavailableException("identity database unavailable: " + ex.getClass().getSimpleName(), ex);
        }
        if (issued == null) {
            throw new InvalidRefreshTokenException();
        }
        return issued;
    }

    /** Same usability rules as the per-request check (LocalSessionIntrospector), under the session row lock. */
    private IssuedSession attemptRefresh(String refreshTokenHash) {
        Optional<AuthSession> found = sessions.findByRefreshTokenHashForUpdate(refreshTokenHash)
                .filter(session -> refreshTokenHash.equals(session.getRefreshTokenHash()));
        if (found.isEmpty()) {
            detectReuse(refreshTokenHash);
            return null;
        }
        if (!found.get().isOpenAt(clock.instant())) {
            return null;
        }
        AuthSession session = found.get();
        Optional<StaffUser> user = users.findById(session.getUserId());
        if (user.isEmpty() || !user.get().isActive() || !accounts.existsById(session.getLoginAccountId())) {
            return null;
        }
        return sessionIssuer.refresh(session);
    }

    /**
     * A rotated-out refresh token presented again: within the grace window it is most likely a concurrent refresh from
     * another tab (refused, session kept); after it, the token was probably copied, so the session is revoked
     * (audit + identity.session.revoked). The revocation commits; the caller still gets 401.
     */
    private void detectReuse(String refreshTokenHash) {
        sessions.findByPreviousRefreshTokenHashForUpdate(refreshTokenHash)
                .filter(session -> refreshTokenHash.equals(session.getPreviousRefreshTokenHash()))
                .filter(session -> session.isOpenAt(clock.instant()))
                .filter(session -> session.getRefreshRotatedAt() == null
                        || clock.instant().isAfter(session.getRefreshRotatedAt().plus(refreshReuseGrace)))
                .ifPresent(revocation::revokeForRefreshReuse);
    }

    @Override
    public void logout(String accessToken, String refreshToken) {
        Optional<String> sessionId = sessionIdOf(accessToken);
        boolean useRefresh = sessionId.isEmpty() && refreshToken != null && !refreshToken.isBlank();
        if (sessionId.isEmpty() && !useRefresh) {
            return;
        }
        // Row lock in both branches: serialises with a concurrent refresh (rotation) of the same session.
        loginTransaction.executeWithoutResult(status -> {
            Optional<AuthSession> session = sessionId.isPresent()
                    ? sessions.findByIdForUpdate(sessionId.get())
                    : sessions.findByRefreshTokenHashForUpdate(tokens.hash(refreshToken));
            session.filter(s -> s.isOpenAt(clock.instant())).ifPresent(revocation::endByLogout);
        });
    }

    private Optional<String> sessionIdOf(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(accessTokenVerifier.verifyIgnoringExpiry(accessToken).sessionId());
        } catch (InvalidAccessTokenException ex) {
            return Optional.empty();
        }
    }

    private LoginOutcome attemptLocal(String loginEmail, String password) {
        boolean missingField = loginEmail == null || loginEmail.isBlank() || password == null || password.isEmpty();
        Optional<LoginAccount> account = missingField
                ? Optional.empty()
                : accounts.findByLoginMethodAndLoginEmailNormalized(LoginMethod.LOCAL, EmailAddresses.normalize(loginEmail));
        String hashToCheck = account.map(LoginAccount::getPasswordHash).orElse(dummyPasswordHash);
        boolean passwordMatches = passwordEncoder.matches(password == null ? "" : password, hashToCheck);

        if (missingField) {
            return failed(LoginMethod.LOCAL, loginEmail, LoginFailureReason.MISSING_FIELD);
        }
        if (account.isEmpty()) {
            return failed(LoginMethod.LOCAL, loginEmail, LoginFailureReason.UNKNOWN_LOGIN);
        }
        if (!passwordMatches) {
            return failed(LoginMethod.LOCAL, loginEmail, LoginFailureReason.WRONG_PASSWORD);
        }
        return openSession(account.get(), loginEmail);
    }

    private LoginOutcome attemptMicrosoft(Optional<String> externalId) {
        if (externalId.isEmpty()) {
            return failed(LoginMethod.MICROSOFT, null, LoginFailureReason.PROVIDER_REJECTED);
        }
        Optional<LoginAccount> account = accounts.findByLoginMethodAndExternalId(LoginMethod.MICROSOFT, externalId.get());
        if (account.isEmpty()) {
            return failed(LoginMethod.MICROSOFT, null, LoginFailureReason.UNKNOWN_LOGIN);
        }
        return openSession(account.get(), account.get().getLoginEmail());
    }

    /**
     * AUTH-02 user conditions, checked under the user's row lock so a concurrent deactivate/delete either sees this
     * session (and revokes it) or makes this login fail - no usable session can survive T (AC-AUTH-21).
     */
    private LoginOutcome openSession(LoginAccount account, String typedLoginEmail) {
        LoginMethod method = account.getLoginMethod();
        Optional<StaffUser> user = users.findByIdForUpdate(account.getUserId());
        if (user.isEmpty()) {
            return failed(method, typedLoginEmail, LoginFailureReason.USER_DELETED);
        }
        if (!user.get().isActive()) {
            return failed(method, typedLoginEmail, LoginFailureReason.USER_INACTIVE);
        }
        if (!accounts.existsById(account.getId())) {
            return failed(method, typedLoginEmail, LoginFailureReason.UNKNOWN_LOGIN);
        }
        return new LoginOutcome(sessionIssuer.open(account));
    }

    private LoginOutcome failed(LoginMethod method, String typedLoginEmail, LoginFailureReason reason) {
        audit.loginFailed(method, typedLoginEmail, reason);
        return new LoginOutcome(null);
    }

    private record LoginOutcome(IssuedSession result) {
        IssuedSession resultOrThrow() {
            if (result == null) {
                throw new LoginFailedException();
            }
            return result;
        }
    }
}
