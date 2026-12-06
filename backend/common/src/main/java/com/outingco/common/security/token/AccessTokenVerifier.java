package com.outingco.common.security.token;

import com.nimbusds.jose.JOSEException;
import com.outingco.common.exception.ServiceUnavailableException;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.security.interfaces.RSAPublicKey;
import java.text.ParseException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Exception messages are fixed strings (never client-supplied alg/kid/claims) and are only logged at debug level by
 * the callers; they are never returned to the client (the filter answers with the generic UNAUTHENTICATED body).
 *
 * <p>Local, offline verification of identity-service access tokens: signature (RS256 by {@code kid}), type, issuer,
 * audience, expiry (with a small clock skew) and a cap on the token lifetime. The cap guarantees that a token can
 * never outlive the denylist entries kept by the services (TTL = max lifetime). No network call.
 */
public class AccessTokenVerifier {

    private final PublicKeyResolver keys;
    private final String issuer;
    private final Duration clockSkew;
    private final Duration maxLifetime;
    private final Clock clock;

    public AccessTokenVerifier(PublicKeyResolver keys, String issuer, Duration clockSkew, Duration maxLifetime, Clock clock) {
        this.keys = keys;
        this.issuer = issuer;
        this.clockSkew = clockSkew;
        this.maxLifetime = maxLifetime;
        this.clock = clock;
    }

    /**
     * @throws InvalidAccessTokenException when the token must not be trusted
     * @throws ServiceUnavailableException when no verification key is available at all
     */
    public AccessTokenClaims verify(String token) {
        return verify(token, false);
    }

    /**
     * Same as {@link #verify(String)} but accepts an expired token. Only for logout, which must work with the token the
     * client still holds (AUTH-12); everything else (signature, issuer, lifetime cap) is still enforced.
     */
    public AccessTokenClaims verifyIgnoringExpiry(String token) {
        return verify(token, true);
    }

    private AccessTokenClaims verify(String token, boolean ignoreExpiry) {
        if (token == null || token.isBlank()) {
            throw new InvalidAccessTokenException("missing token");
        }
        SignedJWT jwt;
        JWTClaimsSet claims;
        try {
            jwt = SignedJWT.parse(token);
            claims = jwt.getJWTClaimsSet();
        } catch (ParseException ex) {
            throw new InvalidAccessTokenException("malformed token");
        }
        verifySignature(jwt);
        return toClaims(claims, ignoreExpiry);
    }

    private void verifySignature(SignedJWT jwt) {
        JWSHeader header = jwt.getHeader();
        if (!AccessTokenFormat.ALGORITHM.equals(header.getAlgorithm())) {
            throw new InvalidAccessTokenException("unexpected algorithm");
        }
        if (!AccessTokenFormat.TYPE.equals(header.getType())) {
            throw new InvalidAccessTokenException("unexpected token type");
        }
        String kid = header.getKeyID();
        if (kid == null || kid.isBlank()) {
            throw new InvalidAccessTokenException("missing kid");
        }
        RSAPublicKey key = keys.find(kid).orElse(null);
        if (key == null) {
            keys.onUnknownKey(kid);
            if (!keys.hasAnyKey()) {
                throw new ServiceUnavailableException("no public key available to verify access tokens", null);
            }
            throw new InvalidAccessTokenException("unknown kid");
        }
        try {
            if (!jwt.verify(new RSASSAVerifier(key))) {
                throw new InvalidAccessTokenException("bad signature");
            }
        } catch (JOSEException ex) {
            throw new InvalidAccessTokenException("signature check failed");
        }
    }

    private AccessTokenClaims toClaims(JWTClaimsSet claims, boolean ignoreExpiry) {
        Instant now = clock.instant();
        if (!issuer.equals(claims.getIssuer())) {
            throw new InvalidAccessTokenException("wrong issuer");
        }
        if (claims.getAudience() == null || !claims.getAudience().contains(AccessTokenFormat.AUDIENCE)) {
            throw new InvalidAccessTokenException("wrong audience");
        }
        Instant issuedAt = instant(claims.getIssueTime(), "iat");
        Instant expiresAt = instant(claims.getExpirationTime(), "exp");
        if (issuedAt.isAfter(now.plus(clockSkew))) {
            throw new InvalidAccessTokenException("issued in the future");
        }
        if (Duration.between(issuedAt, expiresAt).compareTo(maxLifetime) > 0) {
            throw new InvalidAccessTokenException("lifetime exceeds the allowed maximum");
        }
        if (!ignoreExpiry && !now.isBefore(expiresAt.plus(clockSkew))) {
            throw new InvalidAccessTokenException("expired");
        }
        try {
            String userId = required(claims.getSubject(), "sub");
            String sessionId = required(claims.getStringClaim(AccessTokenFormat.CLAIM_SESSION_ID), "sid");
            String loginAccountId = required(claims.getStringClaim(AccessTokenFormat.CLAIM_LOGIN_ACCOUNT_ID), "lac");
            Long version = claims.getLongClaim(AccessTokenFormat.CLAIM_ACCESS_VERSION);
            if (version == null) {
                throw new InvalidAccessTokenException("missing ver");
            }
            List<String> permissions = claims.getStringListClaim(AccessTokenFormat.CLAIM_PERMISSIONS);
            Set<String> perms = permissions == null ? Set.of() : new HashSet<>(permissions);
            return new AccessTokenClaims(userId, loginAccountId, sessionId, perms, version, issuedAt, expiresAt);
        } catch (ParseException ex) {
            throw new InvalidAccessTokenException("malformed claim");
        }
    }

    private static Instant instant(Date date, String name) {
        if (date == null) {
            throw new InvalidAccessTokenException("missing " + name);
        }
        return date.toInstant();
    }

    private static String required(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new InvalidAccessTokenException("missing " + name);
        }
        return value;
    }
}
