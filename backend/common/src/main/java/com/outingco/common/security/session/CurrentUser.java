package com.outingco.common.security.session;

import com.outingco.common.exception.ApplicationException;
import com.outingco.common.exception.ErrorCode;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Access to the caller of the current request (SVC-02). */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static Optional<AuthenticatedUser> find() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthenticatedUser user) {
            return Optional.of(user);
        }
        return Optional.empty();
    }

    /** @throws ApplicationException UNAUTHENTICATED when called outside an authenticated request */
    public static AuthenticatedUser require() {
        return find().orElseThrow(UnauthenticatedException::new);
    }

    /** Raised when code that needs a caller runs without one. */
    public static class UnauthenticatedException extends ApplicationException {
        public UnauthenticatedException() {
            super(ErrorCode.UNAUTHENTICATED, null);
        }
    }
}
