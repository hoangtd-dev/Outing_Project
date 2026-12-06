package com.outingco.identity.service.microsoft;

import static org.assertj.core.api.Assertions.assertThat;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/** Simulated Microsoft tokens signed with a local key (real tenant config pending Q82/Q84). */
class EntraIdTokenVerifierTest {

    private static final String TENANT = "tenant-1";
    private KeyPair trustedKey;
    private EntraIdTokenVerifier verifier;

    @BeforeEach
    void setUp() throws Exception {
        trustedKey = rsa();
        verifier = new EntraIdTokenVerifier(
                NimbusJwtDecoder.withPublicKey((RSAPublicKey) trustedKey.getPublic()).build(), TENANT);
    }

    @Test
    void validTokenYieldsOidAsExternalId() throws Exception {
        assertThat(verifier.verifyAndGetExternalId(token(trustedKey, TENANT, "X1"))).contains("X1");
    }

    @Test
    void otherTenantIsRejected() throws Exception {
        assertThat(verifier.verifyAndGetExternalId(token(trustedKey, "other-tenant", "X1"))).isEmpty();
    }

    @Test
    void untrustedSignatureIsRejected() throws Exception {
        assertThat(verifier.verifyAndGetExternalId(token(rsa(), TENANT, "X1"))).isEmpty();
    }

    @Test
    void garbageOrMissingTokenIsRejected() {
        assertThat(verifier.verifyAndGetExternalId("not-a-jwt")).isEmpty();
        assertThat(verifier.verifyAndGetExternalId(null)).isEmpty();
    }

    private static String token(KeyPair key, String tenant, String oid) throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject("pairwise-sub")
                .claim("tid", tenant)
                .claim("oid", oid)
                .claim("preferred_username", "a@x.com")
                .issueTime(new Date())
                .expirationTime(Date.from(Instant.now().plusSeconds(300)))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
        jwt.sign(new RSASSASigner(key.getPrivate()));
        return jwt.serialize();
    }

    private static KeyPair rsa() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }
}
