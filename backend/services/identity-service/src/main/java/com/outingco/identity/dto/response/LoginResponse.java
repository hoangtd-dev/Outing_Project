package com.outingco.identity.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/**
 * Result of a successful login or refresh. Send the access token as {@code Authorization: Bearer <accessToken>} to
 * every service; before it expires (or on 401), call refresh with the refresh token.
 */
public record LoginResponse(
        @Schema(description = "Signed access token (JWT RS256), short-lived", requiredMode = Schema.RequiredMode.REQUIRED)
        String accessToken,
        @Schema(example = "Bearer", requiredMode = Schema.RequiredMode.REQUIRED) String tokenType,
        @Schema(description = "Absolute session expiry (A-206), not extended by activity or refresh",
                requiredMode = Schema.RequiredMode.REQUIRED) Instant expiresAt,
        @Schema(description = "Expiry of this access token (never after expiresAt)",
                requiredMode = Schema.RequiredMode.REQUIRED) Instant accessTokenExpiresAt,
        @Schema(description = "Opaque refresh token, single use (rotated on every refresh). Keep it secret",
                requiredMode = Schema.RequiredMode.REQUIRED) String refreshToken) {

    @Override
    public String toString() {
        return "LoginResponse[expiresAt=" + expiresAt + ", accessTokenExpiresAt=" + accessTokenExpiresAt + ", tokens=***]";
    }
}
