package com.outingco.identity.service.token;

import com.nimbusds.jwt.JWTClaimsSet;
import com.outingco.common.security.token.AccessTokenFormat;
import com.outingco.identity.config.AuthProperties;
import com.outingco.identity.entity.AuthSession;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Mints access tokens (format: {@link AccessTokenFormat}). Expiry = min(now + TTL, session absolute expiry), so a token
 * never outlives its session's 8-hour limit (A-206).
 */
@Component
public class AccessTokenIssuer {

    private final SigningKeyRing keyRing;
    private final AuthProperties.Jwt settings;

    public AccessTokenIssuer(SigningKeyRing keyRing, AuthProperties properties) {
        this.keyRing = keyRing;
        this.settings = properties.getJwt();
    }

    public IssuedAccessToken issue(AuthSession session, Collection<String> permissions, long accessVersion, Instant now) {
        Instant ttlExpiry = now.plus(settings.getAccessTokenTtl());
        Instant expiresAt = ttlExpiry.isBefore(session.getExpiresAt()) ? ttlExpiry : session.getExpiresAt();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(settings.getIssuer())
                .audience(AccessTokenFormat.AUDIENCE)
                .subject(String.valueOf(session.getUserId()))
                .jwtID(UUID.randomUUID().toString())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(expiresAt))
                .claim(AccessTokenFormat.CLAIM_SESSION_ID, session.getId())
                .claim(AccessTokenFormat.CLAIM_LOGIN_ACCOUNT_ID, String.valueOf(session.getLoginAccountId()))
                .claim(AccessTokenFormat.CLAIM_PERMISSIONS, permissions.stream().sorted().toList())
                .claim(AccessTokenFormat.CLAIM_ACCESS_VERSION, accessVersion)
                .build();
        return new IssuedAccessToken(keyRing.sign(claims), expiresAt);
    }
}
