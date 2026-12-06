package com.outingco.common.security;

import com.outingco.common.exception.PermissionDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Default implementation: effective permissions (union of roles, UM-10) are expected as granted authorities
 * in the authenticated principal (populated from the JWT issued by identity-service - wired in feature 03).
 */
public class AuthorityPermissionChecker implements PermissionChecker {

    @Override
    public boolean has(Permission permission) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }
        String required = permission.toAuthority();
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(required::equals);
    }

    @Override
    public void require(Permission permission) {
        if (!has(permission)) {
            throw new PermissionDeniedException();
        }
    }
}
