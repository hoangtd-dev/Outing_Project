package com.outingco.identity.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

/** Optional body of logout: identifies the session when no (or an unusable) access token is sent. */
public record LogoutRequest(@Schema(description = "Refresh token of the session to end") String refreshToken) {

    @Override
    public String toString() {
        return "LogoutRequest[refreshToken=***]";
    }
}
