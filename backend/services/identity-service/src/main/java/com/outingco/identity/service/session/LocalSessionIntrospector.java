package com.outingco.identity.service.session;

import com.outingco.common.exception.ServiceUnavailableException;
import com.outingco.common.security.session.AuthenticatedUser;
import com.outingco.common.security.session.SessionIntrospector;
import com.outingco.common.security.token.AccessTokenClaims;
import com.outingco.common.security.token.AccessTokenVerifier;
import com.outingco.common.security.token.InvalidAccessTokenException;
import com.outingco.identity.entity.AuthSession;
import com.outingco.identity.entity.StaffUser;
import com.outingco.identity.repository.AppPermissionRepository;
import com.outingco.identity.repository.AuthSessionRepository;
import com.outingco.identity.repository.LoginAccountRepository;
import com.outingco.identity.repository.StaffUserRepository;
import java.time.Clock;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * identity-service's own check (it owns the data, so it keeps the strict behaviour): the access token must be validly
 * signed and unexpired, AND its session must still be usable in the database right now - not revoked, before absolute
 * expiry, login account not deleted, user Active and not deleted. Permissions are read live (not from the token), so
 * role/grant changes apply to identity-service's own endpoints on the next request.
 */
@Service
public class LocalSessionIntrospector implements SessionIntrospector {

    private final AccessTokenVerifier verifier;
    private final AuthSessionRepository sessions;
    private final StaffUserRepository users;
    private final LoginAccountRepository accounts;
    private final AppPermissionRepository permissions;
    private final Clock clock;

    public LocalSessionIntrospector(AccessTokenVerifier verifier, AuthSessionRepository sessions,
                                    StaffUserRepository users, LoginAccountRepository accounts,
                                    AppPermissionRepository permissions, Clock clock) {
        this.verifier = verifier;
        this.sessions = sessions;
        this.users = users;
        this.accounts = accounts;
        this.permissions = permissions;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.READ_COMMITTED)
    public Optional<AuthenticatedUser> introspect(String accessToken) {
        AccessTokenClaims claims;
        try {
            claims = verifier.verify(accessToken);
        } catch (InvalidAccessTokenException ex) {
            return Optional.empty();
        }
        try {
            return resolve(claims);
        } catch (DataAccessException | TransactionException ex) {
            throw new ServiceUnavailableException("identity database unavailable: " + ex.getClass().getSimpleName(), ex);
        }
    }

    private Optional<AuthenticatedUser> resolve(AccessTokenClaims claims) {
        Optional<AuthSession> found = sessions.findById(claims.sessionId());
        if (found.isEmpty() || !found.get().isOpenAt(clock.instant())
                || !String.valueOf(found.get().getUserId()).equals(claims.userId())) {
            return Optional.empty();
        }
        AuthSession session = found.get();
        Optional<StaffUser> user = users.findById(session.getUserId());
        if (user.isEmpty() || !user.get().isActive() || !accounts.existsById(session.getLoginAccountId())) {
            return Optional.empty();
        }
        var effective = permissions.findEffectiveForUser(session.getUserId()).stream()
                .map(p -> p.toPermission().toAuthority())
                .collect(Collectors.toSet());
        return Optional.of(new AuthenticatedUser(String.valueOf(session.getUserId()),
                String.valueOf(session.getLoginAccountId()), session.getId(), effective));
    }
}
