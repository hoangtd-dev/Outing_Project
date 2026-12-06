package com.outingco.identity.dto.response;

/** Result of deactivate/reactivate. */
public record UserStatusResponse(Long userId, boolean active) {
}
