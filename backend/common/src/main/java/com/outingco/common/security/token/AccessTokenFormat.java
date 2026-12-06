package com.outingco.common.security.token;

import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;

/**
 * Contract of the access token shared by identity-service (issuer) and every service (verifier).
 * JWS compact, RS256, header {@code typ=at+jwt} and {@code kid}. Claims: {@code iss}, {@code aud}, {@code sub}
 * (staff user id), {@code sid} (session id), {@code lac} (login account id), {@code perms} (effective permissions,
 * {@code Resource/Feature/Action}), {@code ver} (user access version), {@code iat}, {@code exp}, {@code jti}.
 */
public final class AccessTokenFormat {

    public static final JWSAlgorithm ALGORITHM = JWSAlgorithm.RS256;
    public static final JOSEObjectType TYPE = new JOSEObjectType("at+jwt");
    public static final String AUDIENCE = "outingco";
    public static final String CLAIM_SESSION_ID = "sid";
    public static final String CLAIM_LOGIN_ACCOUNT_ID = "lac";
    public static final String CLAIM_PERMISSIONS = "perms";
    public static final String CLAIM_ACCESS_VERSION = "ver";

    private AccessTokenFormat() {
    }
}
