package com.outingco.identity.service.token;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.outingco.common.security.token.AccessTokenVerifier;
import com.outingco.common.security.token.TestTokens;
import com.outingco.identity.config.AuthProperties;
import com.outingco.identity.entity.AuthSession;
import com.outingco.identity.entity.LoginAccount;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class SigningKeyRingTest {

    private static final TestTokens.Key OLD = TestTokens.newKey("2026-01");
    private static final TestTokens.Key NEW = TestTokens.newKey("2026-06");

    private static AuthProperties properties(String keys, String active, boolean ephemeral) {
        AuthProperties properties = new AuthProperties();
        properties.getJwt().setSigningKeys(keys);
        properties.getJwt().setActiveKeyId(active);
        properties.getJwt().setAllowEphemeralKey(ephemeral);
        return properties;
    }

    private static AuthSession session(Instant expiresAt) {
        LoginAccount account = LoginAccount.local(10L, "a@x.com", "h");
        ReflectionTestUtils.setField(account, "id", 3L);
        return new AuthSession("hash", account, Instant.now(), expiresAt);
    }

    @Test
    void rotationSignsWithTheActiveKeyAndStillAcceptsAndPublishesTheOldOne() throws Exception {
        AuthProperties properties = properties("2026-01:" + OLD.privateBase64() + ",2026-06:" + NEW.privateBase64(),
                "2026-06", false);
        SigningKeyRing ring = new SigningKeyRing(properties);
        AccessTokenIssuer issuer = new AccessTokenIssuer(ring, properties);
        AccessTokenVerifier verifier = new AccessTokenVerifier(ring, "outingco-identity", Duration.ofSeconds(30),
                Duration.ofMinutes(11), Clock.systemUTC());

        String token = issuer.issue(session(Instant.now().plusSeconds(3600)), Set.of("A/B/C"), 4, Instant.now()).token();
        assertThat(SignedJWT.parse(token).getHeader().getKeyID()).isEqualTo("2026-06");
        assertThat(verifier.verify(token).accessVersion()).isEqualTo(4);
        assertThat(verifier.verify(TestTokens.token(OLD).sign())).isNotNull();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> jwks = (List<Map<String, Object>>) ring.publicJwks().get("keys");
        assertThat(jwks).extracting(k -> k.get("kid")).containsExactly("2026-01", "2026-06");
        assertThat(jwks).allSatisfy(k -> assertThat(k).doesNotContainKey("d"));
    }

    @Test
    void accessTokenNeverOutlivesTheSession() {
        AuthProperties properties = properties("k:" + NEW.privateBase64(), null, false);
        AccessTokenIssuer issuer = new AccessTokenIssuer(new SigningKeyRing(properties), properties);
        Instant now = Instant.now();
        Instant sessionEnd = now.plus(Duration.ofMinutes(3));
        assertThat(issuer.issue(session(sessionEnd), Set.of(), 0, now).expiresAt()).isEqualTo(sessionEnd);
        Instant farEnd = now.plus(Duration.ofHours(8));
        assertThat(issuer.issue(session(farEnd), Set.of(), 0, now).expiresAt()).isEqualTo(now.plus(Duration.ofMinutes(10)));
    }

    @Test
    void misconfigurationFailsAtStartup() {
        assertThatThrownBy(() -> new SigningKeyRing(properties(null, null, false)))
                .hasMessageContaining("JWT_SIGNING_KEYS");
        assertThatThrownBy(() -> new SigningKeyRing(properties("a:" + OLD.privateBase64() + ",b:" + NEW.privateBase64(), null, false)))
                .hasMessageContaining("JWT_ACTIVE_KEY_ID");
        assertThatThrownBy(() -> new SigningKeyRing(properties("a:" + OLD.privateBase64(), "zzz", false)))
                .hasMessageContaining("zzz");
        assertThat(new SigningKeyRing(properties(null, null, true)).activeKeyId()).startsWith("ephemeral-");
    }

    @Test
    void signedClaimsUseTheSharedFormat() throws Exception {
        AuthProperties properties = properties("k:" + NEW.privateBase64(), null, false);
        String token = new SigningKeyRing(properties).sign(new JWTClaimsSet.Builder().subject("x").build());
        assertThat(SignedJWT.parse(token).getHeader().getType().getType()).isEqualTo("at+jwt");
    }
}
