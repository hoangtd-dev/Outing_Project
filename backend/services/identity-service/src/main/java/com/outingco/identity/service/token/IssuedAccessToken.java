package com.outingco.identity.service.token;

import java.time.Instant;

public record IssuedAccessToken(String token, Instant expiresAt) {

    @Override
    public String toString() {
        return "IssuedAccessToken[expiresAt=" + expiresAt + ", token=***]";
    }
}
