package com.outingco.common.security.token;

/** The token cannot be trusted (malformed, bad signature, unknown key, wrong issuer, expired ...) -> "unauthenticated". */
public class InvalidAccessTokenException extends RuntimeException {

    public InvalidAccessTokenException(String reason) {
        super(reason);
    }
}
