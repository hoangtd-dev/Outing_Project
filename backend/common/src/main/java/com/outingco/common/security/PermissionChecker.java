package com.outingco.common.security;

/**
 * GEN-08 hook: every action checks permission server-side. Scope Own/All (A-25) is resolved by the
 * owning service on top of this check, because "own" depends on that service's data.
 *
 * <p>Usage at service layer: {@code @PreAuthorize("@permissionChecker.has('Venue','Venues','Create')")}
 * or programmatically via {@link #require(Permission)}.
 */
public interface PermissionChecker {

    boolean has(Permission permission);

    default boolean has(String resource, String feature, String action) {
        return has(new Permission(resource, feature, action));
    }

    /** @throws com.outingco.common.exception.PermissionDeniedException when missing (A-52). */
    void require(Permission permission);
}
