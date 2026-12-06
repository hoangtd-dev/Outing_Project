package com.outingco.common.security.session;

import java.util.Optional;

/**
 * Port used by every service to resolve an access token into the calling user (SVC-02).
 * Other services: {@link JwtSessionIntrospector} (offline signature check + Kafka-fed denylist).
 * identity-service: its own implementation (signature check + live database check).
 */
public interface SessionIntrospector {

    /**
     * @return the caller when the token is usable right now; empty when it is invalid, expired, revoked, or outdated
     *         (-> "unauthenticated")
     * @throws com.outingco.common.exception.ServiceUnavailableException when the state cannot be determined
     *         (-> "temporarily unavailable", fail closed)
     */
    Optional<AuthenticatedUser> introspect(String accessToken);
}
