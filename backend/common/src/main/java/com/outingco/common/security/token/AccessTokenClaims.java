package com.outingco.common.security.token;

import java.time.Instant;
import java.util.Set;

/**
 * Verified content of an access token issued by identity-service.
 *
 * @param accessVersion the user's access version when the token was issued; a token is stale once identity-service
 *                      announces a higher version for that user (permission change, deactivation)
 */
public record AccessTokenClaims(
        String userId,
        String loginAccountId,
        String sessionId,
        Set<String> permissions,
        long accessVersion,
        Instant issuedAt,
        Instant expiresAt) {

    public AccessTokenClaims {
        permissions = permissions == null ? Set.of() : Set.copyOf(permissions);
    }
}
