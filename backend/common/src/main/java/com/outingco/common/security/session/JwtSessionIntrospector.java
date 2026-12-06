package com.outingco.common.security.session;

import com.outingco.common.security.revocation.RevocationDenylist;
import com.outingco.common.security.token.AccessTokenClaims;
import com.outingco.common.security.token.AccessTokenVerifier;
import com.outingco.common.security.token.InvalidAccessTokenException;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Default {@link SessionIntrospector} of every service except identity-service. Fully local, no call to
 * identity-service on the request path:
 * <ol>
 *   <li>signature/issuer/expiry of the access token (public keys from JWKS) - invalid -> 401;
 *       no public key at all (JWKS never loaded, no fallback) -> 503</li>
 *   <li>local denylist fed by Kafka (revoked session, outdated access version) - listed -> 401</li>
 * </ol>
 * Kafka slow or down does not block requests: a revoked token is accepted at most until its {@code exp} (A-218).
 */
public class JwtSessionIntrospector implements SessionIntrospector {

    private static final Logger log = LoggerFactory.getLogger(JwtSessionIntrospector.class);

    private final AccessTokenVerifier verifier;
    private final RevocationDenylist denylist;

    public JwtSessionIntrospector(AccessTokenVerifier verifier, RevocationDenylist denylist) {
        this.verifier = verifier;
        this.denylist = denylist;
    }

    @Override
    public Optional<AuthenticatedUser> introspect(String accessToken) {
        AccessTokenClaims claims;
        try {
            claims = verifier.verify(accessToken);
        } catch (InvalidAccessTokenException ex) {
            log.debug("Access token rejected: {}", ex.getMessage());
            return Optional.empty();
        }
        if (denylist.isRevoked(claims)) {
            log.debug("Access token of session {} rejected: revoked or outdated access version", claims.sessionId());
            return Optional.empty();
        }
        return Optional.of(new AuthenticatedUser(claims.userId(), claims.loginAccountId(), claims.sessionId(),
                claims.permissions()));
    }
}
