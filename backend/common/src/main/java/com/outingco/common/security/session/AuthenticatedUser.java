package com.outingco.common.security.session;

import java.util.Set;
import org.springframework.security.core.AuthenticatedPrincipal;

/**
 * SVC-02: the caller of the current request, as resolved by identity-service for this very request.
 * {@link #getName()} is the staff user id, so GEN-01 audit columns (SecurityAuditorAware) record it.
 *
 * @param permissions effective permissions in authority form {@code Resource/Feature/Action} (UM-10)
 */
public record AuthenticatedUser(String userId, String loginAccountId, String sessionId, Set<String> permissions)
        implements AuthenticatedPrincipal {

    public AuthenticatedUser {
        permissions = permissions == null ? Set.of() : Set.copyOf(permissions);
    }

    @Override
    public String getName() {
        return userId;
    }
}
