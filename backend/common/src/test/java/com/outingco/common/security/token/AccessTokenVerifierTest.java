package com.outingco.common.security.token;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AccessTokenVerifierTest {

    private static final TestTokens.Key KEY = TestTokens.newKey("k1");
    private static final TestTokens.Key OTHER = TestTokens.newKey("k2");
    private final List<String> unknownKids = new ArrayList<>();

    private AccessTokenVerifier verifier(PublicKeyResolver keys) {
        PublicKeyResolver recording = new PublicKeyResolver() {
            @Override
            public Optional<java.security.interfaces.RSAPublicKey> find(String keyId) {
                return keys.find(keyId);
            }

            @Override
            public void onUnknownKey(String keyId) {
                unknownKids.add(keyId);
            }
        };
        return new AccessTokenVerifier(recording, TestTokens.ISSUER, Duration.ofSeconds(30), Duration.ofMinutes(15),
                Clock.systemUTC());
    }

    @Test
    void validTokenYieldsItsClaims() {
        String token = TestTokens.token(KEY).user("5").session("s-1").permissions("Client/Profiles/View").version(3).sign();
        AccessTokenClaims claims = verifier(KEY.resolver()).verify(token);
        assertThat(claims.userId()).isEqualTo("5");
        assertThat(claims.sessionId()).isEqualTo("s-1");
        assertThat(claims.loginAccountId()).isEqualTo("70");
        assertThat(claims.permissions()).containsExactly("Client/Profiles/View");
        assertThat(claims.accessVersion()).isEqualTo(3);
    }

    @Test
    void expiredTokenIsRejectedBeyondClockSkewButAcceptedForLogout() {
        String token = TestTokens.token(KEY).issuedAt(Instant.now().minus(Duration.ofMinutes(11))).sign();
        assertThatThrownBy(() -> verifier(KEY.resolver()).verify(token)).isInstanceOf(InvalidAccessTokenException.class)
                .hasMessage("expired");
        assertThat(verifier(KEY.resolver()).verifyIgnoringExpiry(token).userId()).isEqualTo("7");

        String withinSkew = TestTokens.token(KEY).issuedAt(Instant.now().minus(Duration.ofSeconds(610))).sign();
        assertThat(verifier(KEY.resolver()).verify(withinSkew)).isNotNull();
    }

    @Test
    void tokenSignedWithAnotherKeyUnderAKnownKidIsRejected() {
        String forged = TestTokens.token(OTHER).headerKid("k1").sign();
        assertThatThrownBy(() -> verifier(KEY.resolver()).verify(forged)).hasMessage("bad signature");
    }

    @Test
    void unknownKidIsRejectedAndReportedForBackgroundRefresh() {
        String token = TestTokens.token(OTHER).sign();
        assertThatThrownBy(() -> verifier(KEY.resolver()).verify(token)).hasMessage("unknown kid");
        assertThat(unknownKids).containsExactly("k2");
    }

    @Test
    void tamperedPayloadIsRejected() {
        String token = TestTokens.token(KEY).permissions().sign();
        String[] parts = token.split("\\.");
        String other = TestTokens.token(KEY).permissions("User/Staff users/Deactivate").sign().split("\\.")[1];
        assertThatThrownBy(() -> verifier(KEY.resolver()).verify(parts[0] + "." + other + "." + parts[2]))
                .hasMessage("bad signature");
    }

    @Test
    void wrongIssuerLongLifetimeAndGarbageAreRejected() {
        AccessTokenVerifier verifier = verifier(KEY.resolver());
        assertThatThrownBy(() -> verifier.verify(TestTokens.token(KEY).issuer("evil").sign())).hasMessage("wrong issuer");
        assertThatThrownBy(() -> verifier.verify(TestTokens.token(KEY).lifetime(Duration.ofHours(8)).sign()))
                .hasMessage("lifetime exceeds the allowed maximum");
        assertThatThrownBy(() -> verifier.verify("not-a-jwt")).hasMessage("malformed token");
        assertThatThrownBy(() -> verifier.verify(null)).hasMessage("missing token");
        // alg=none / unsigned token
        String token = TestTokens.token(KEY).sign();
        String unsigned = new com.nimbusds.jwt.PlainJWT(parseClaims(token)).serialize();
        assertThatThrownBy(() -> verifier.verify(unsigned)).isInstanceOf(InvalidAccessTokenException.class);
    }

    @Test
    void rotationOldAndNewKeysAreBothAcceptedWhileBothArePublished() {
        PublicKeyResolver both = kid -> "k1".equals(kid) ? Optional.of(KEY.publicKey())
                : "k2".equals(kid) ? Optional.of(OTHER.publicKey()) : Optional.empty();
        assertThat(verifier(both).verify(TestTokens.token(KEY).sign())).isNotNull();
        assertThat(verifier(both).verify(TestTokens.token(OTHER).sign())).isNotNull();
        // old key retired from the key set -> its tokens are no longer accepted
        assertThatThrownBy(() -> verifier(OTHER.resolver()).verify(TestTokens.token(KEY).sign()))
                .hasMessage("unknown kid");
    }

    @Test
    void noPublicKeyAtAllIsServiceUnavailableNotUnauthenticated() {
        PublicKeyResolver empty = new PublicKeyResolver() {
            @Override
            public Optional<java.security.interfaces.RSAPublicKey> find(String keyId) {
                return Optional.empty();
            }

            @Override
            public boolean hasAnyKey() {
                return false;
            }
        };
        AccessTokenVerifier verifier = new AccessTokenVerifier(empty, TestTokens.ISSUER, Duration.ofSeconds(30),
                Duration.ofMinutes(15), Clock.systemUTC());
        assertThatThrownBy(() -> verifier.verify(TestTokens.token(KEY).sign()))
                .isInstanceOf(com.outingco.common.exception.ServiceUnavailableException.class);
    }

    private static com.nimbusds.jwt.JWTClaimsSet parseClaims(String token) {
        try {
            return com.nimbusds.jwt.SignedJWT.parse(token).getJWTClaimsSet();
        } catch (java.text.ParseException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
