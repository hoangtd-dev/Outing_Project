package com.outingco.identity.service;

import com.outingco.identity.service.session.IssuedSession;

/** S1..S4: login (Local, Microsoft), token refresh and logout. */
public interface AuthService {

    /** @throws com.outingco.identity.exception.LoginFailedException on any failure (generic, AUTH-09) */
    IssuedSession loginLocal(String loginEmail, String password);

    /** @throws com.outingco.identity.exception.LoginFailedException on any failure (generic, AUTH-08/09) */
    IssuedSession loginMicrosoft(String idToken);

    /**
     * New access token (and rotated refresh token) for a still-usable session; never past the session's absolute
     * expiry (A-206).
     *
     * @throws com.outingco.identity.exception.InvalidRefreshTokenException unknown/rotated token, session revoked or
     *         expired, user not Active, login account deleted (401)
     * @throws com.outingco.common.exception.ServiceUnavailableException database unavailable (503)
     */
    IssuedSession refresh(String refreshToken);

    /**
     * Ends the session identified by the access token (signature checked, expiry ignored) or else by the refresh
     * token, if it is still usable; otherwise does nothing (AUTH-12). Never fails.
     */
    void logout(String accessToken, String refreshToken);
}
