package com.outingco.identity.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

/** Not bean-validated on purpose: a missing token gets the same 401 as an invalid one. */
public record RefreshTokenRequest(
        @Schema(description = "Refresh token from the last login/refresh", requiredMode = Schema.RequiredMode.REQUIRED)
        String refreshToken) {

    @Override
    public String toString() {
        return "RefreshTokenRequest[refreshToken=***]";
    }
}
