package com.outingco.identity.service.session;

import java.time.Instant;

/**
 * Tokens handed to the client after login or refresh. Raw tokens are returned once and never stored.
 *
 * @param sessionExpiresAt absolute session expiry (A-206); no refresh works past it
 */
public record IssuedSession(String accessToken, Instant accessTokenExpiresAt, String refreshToken, String sessionId,
                            Instant sessionExpiresAt) {

    @Override
    public String toString() {
        return "IssuedSession[sessionId=" + sessionId + ", accessTokenExpiresAt=" + accessTokenExpiresAt
                + ", sessionExpiresAt=" + sessionExpiresAt + ", tokens=***]";
    }
}
