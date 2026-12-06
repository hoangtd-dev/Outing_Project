package com.outingco.identity.service.token;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.outingco.common.security.token.AccessTokenFormat;
import com.outingco.common.security.token.PublicKeyResolver;
import com.outingco.common.security.token.RsaKeys;
import com.outingco.identity.config.AuthProperties;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * RSA keys of identity-service. The active key signs new access tokens; every configured key is published in JWKS
 * and accepted for verification, which is what makes rotation possible:
 * <ol>
 *   <li>add the new key to {@code JWT_SIGNING_KEYS} (active unchanged) and wait one JWKS refresh interval</li>
 *   <li>switch {@code JWT_ACTIVE_KEY_ID} to the new key</li>
 *   <li>after one access-token TTL, remove the old key</li>
 * </ol>
 */
@Component
public class SigningKeyRing implements PublicKeyResolver {

    private static final Logger log = LoggerFactory.getLogger(SigningKeyRing.class);

    private record SigningKey(String kid, RSAPrivateCrtKey privateKey, RSAPublicKey publicKey) {
    }

    private final Map<String, SigningKey> keys = new LinkedHashMap<>();
    private final SigningKey active;

    public SigningKeyRing(AuthProperties properties) {
        AuthProperties.Jwt jwt = properties.getJwt();
        RsaKeys.parseList(jwt.getSigningKeys()).forEach((kid, value) -> {
            RSAPrivateCrtKey privateKey = RsaKeys.privateKey(value);
            keys.put(kid, new SigningKey(kid, privateKey, RsaKeys.publicKeyOf(privateKey)));
        });
        if (keys.isEmpty()) {
            if (!jwt.isAllowEphemeralKey()) {
                throw new IllegalStateException("outingco.auth.jwt.signing-keys (env JWT_SIGNING_KEYS) must be set: "
                        + "kid:base64-PKCS8-RSA-private-key. See backend/README.md");
            }
            SigningKey ephemeral = generate("ephemeral-" + UUID.randomUUID());
            keys.put(ephemeral.kid(), ephemeral);
            log.warn("No JWT signing key configured: using an ephemeral key (test/dev only, tokens die with the process)");
        }
        String activeId = jwt.getActiveKeyId();
        if (activeId == null || activeId.isBlank()) {
            if (keys.size() != 1) {
                throw new IllegalStateException("outingco.auth.jwt.active-key-id (env JWT_ACTIVE_KEY_ID) is required "
                        + "when several signing keys are configured");
            }
            activeId = keys.keySet().iterator().next();
        }
        active = keys.get(activeId);
        if (active == null) {
            throw new IllegalStateException("Active JWT key id '" + activeId + "' is not among the signing keys");
        }
        for (SigningKey key : keys.values()) {
            if (key.publicKey().getModulus().bitLength() < 2048) {
                throw new IllegalStateException("JWT signing key " + key.kid() + " is shorter than 2048 bits");
            }
        }
    }

    @Override
    public Optional<RSAPublicKey> find(String keyId) {
        return Optional.ofNullable(keys.get(keyId)).map(SigningKey::publicKey);
    }

    public String activeKeyId() {
        return active.kid();
    }

    public String sign(JWTClaimsSet claims) {
        JWSHeader header = new JWSHeader.Builder(AccessTokenFormat.ALGORITHM)
                .type(AccessTokenFormat.TYPE).keyID(active.kid()).build();
        SignedJWT jwt = new SignedJWT(header, claims);
        try {
            jwt.sign(new RSASSASigner(active.privateKey()));
        } catch (JOSEException ex) {
            throw new IllegalStateException("Cannot sign access token", ex);
        }
        return jwt.serialize();
    }

    /** Public part only (JWKS document). */
    public Map<String, Object> publicJwks() {
        List<JWK> jwks = keys.values().stream()
                .<JWK>map(k -> new RSAKey.Builder(k.publicKey()).keyID(k.kid()).keyUse(KeyUse.SIGNATURE)
                        .algorithm(AccessTokenFormat.ALGORITHM).build())
                .toList();
        return new JWKSet(jwks).toJSONObject(true);
    }

    private static SigningKey generate(String kid) {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            var pair = generator.generateKeyPair();
            return new SigningKey(kid, (RSAPrivateCrtKey) pair.getPrivate(), (RSAPublicKey) pair.getPublic());
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
