package com.outingco.common.security.token;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Test helper shared with the services (common test-jar): RSA key pairs and access-token minting. */
public final class TestTokens {

    public static final String ISSUER = "outingco-identity";

    private TestTokens() {
    }

    public record Key(String kid, KeyPair pair) {
        public RSAPublicKey publicKey() { return (RSAPublicKey) pair.getPublic(); }
        public RSAPrivateKey privateKey() { return (RSAPrivateKey) pair.getPrivate(); }
        /** base64 X.509, the format of {@code fallback-public-keys} */
        public String publicBase64() { return Base64.getEncoder().encodeToString(pair.getPublic().getEncoded()); }
        /** base64 PKCS#8, the format of identity's {@code JWT_SIGNING_KEYS} */
        public String privateBase64() { return Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded()); }
        public PublicKeyResolver resolver() { return id -> kid.equals(id) ? Optional.of(publicKey()) : Optional.empty(); }
        public RSAKey jwk() { return new RSAKey.Builder(publicKey()).keyID(kid).keyUse(KeyUse.SIGNATURE).algorithm(JWSAlgorithm.RS256).build(); }
    }

    public static Key newKey(String kid) {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return new Key(kid, generator.generateKeyPair());
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public static String jwks(Key... keys) {
        return new JWKSet(List.of(keys).stream().map(k -> (com.nimbusds.jose.jwk.JWK) k.jwk()).toList()).toString();
    }

    public static Builder token(Key key) {
        return new Builder(key);
    }

    public static final class Builder {
        private final Key key;
        private String headerKid;
        private String issuer = ISSUER;
        private String userId = "7";
        private String loginAccountId = "70";
        private String sessionId = UUID.randomUUID().toString();
        private List<String> permissions = List.of();
        private long version = 0;
        private Instant issuedAt = Instant.now();
        private Duration lifetime = Duration.ofMinutes(10);

        private Builder(Key key) {
            this.key = key;
            this.headerKid = key.kid();
        }

        public Builder headerKid(String kid) { this.headerKid = kid; return this; }
        public Builder issuer(String v) { this.issuer = v; return this; }
        public Builder user(String v) { this.userId = v; return this; }
        public Builder session(String v) { this.sessionId = v; return this; }
        public Builder permissions(String... v) { this.permissions = List.of(v); return this; }
        public Builder version(long v) { this.version = v; return this; }
        public Builder issuedAt(Instant v) { this.issuedAt = v; return this; }
        public Builder lifetime(Duration v) { this.lifetime = v; return this; }

        public String sign() {
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .issuer(issuer).audience(AccessTokenFormat.AUDIENCE).subject(userId)
                    .jwtID(UUID.randomUUID().toString())
                    .issueTime(Date.from(issuedAt)).expirationTime(Date.from(issuedAt.plus(lifetime)))
                    .claim(AccessTokenFormat.CLAIM_SESSION_ID, sessionId)
                    .claim(AccessTokenFormat.CLAIM_LOGIN_ACCOUNT_ID, loginAccountId)
                    .claim(AccessTokenFormat.CLAIM_PERMISSIONS, permissions)
                    .claim(AccessTokenFormat.CLAIM_ACCESS_VERSION, version)
                    .build();
            JWSHeader header = new JWSHeader.Builder(AccessTokenFormat.ALGORITHM)
                    .type(AccessTokenFormat.TYPE).keyID(headerKid).build();
            SignedJWT jwt = new SignedJWT(header, claims);
            try {
                jwt.sign(new RSASSASigner(key.privateKey()));
            } catch (JOSEException ex) {
                throw new IllegalStateException(ex);
            }
            return jwt.serialize();
        }
    }
}
