package com.outingco.identity.it;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.JsonNode;
import com.nimbusds.jwt.SignedJWT;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Access token + refresh token lifecycle with the production session length (8 h, A-206) and a short access token.
 */
class TokenLifecycleIntegrationTest extends IdentityIntegrationTestBase {

    private static final String PASSWORD = "Refr3sh-pass";

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registerDatabase(registry, "it_token_lifecycle");
        registry.add("outingco.auth.session-duration", () -> "PT8H");
        registry.add("outingco.auth.jwt.access-token-ttl", () -> "PT10M");
    }

    private String email;
    private Long userId;

    @org.springframework.boot.test.mock.mockito.SpyBean
    private com.outingco.identity.repository.AuthSessionRepository sessionRepository;

    @org.junit.jupiter.api.AfterEach
    void identityBackUp() {
        org.mockito.Mockito.reset(sessionRepository);
    }

    private String adminToken() throws Exception {
        String adminEmail = TestData.uniqueEmail("admin21");
        Long admin = data.user("Admin21");
        java.util.List<com.outingco.common.security.Permission> permissions =
                new java.util.ArrayList<>(com.outingco.identity.service.admin.AdminDefinition.MINIMUM_PERMISSIONS);
        permissions.add(new com.outingco.common.security.Permission("User", "Staff users", "View"));
        data.assign(admin, data.role("admin21", permissions));
        data.localAccount(admin, adminEmail, PASSWORD);
        return token(adminEmail, PASSWORD);
    }

    @BeforeEach
    void user() {
        email = TestData.uniqueEmail("refresh");
        userId = data.user("Refresh");
        data.localAccount(userId, email, PASSWORD);
    }

    private JsonNode login() throws Exception {
        MvcResult result = loginLocal(email, PASSWORD);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        return body(result);
    }

    @Test
    void loginIssuesSignedShortLivedAccessTokenAndOpaqueRefreshToken() throws Exception {
        JsonNode login = login();
        Instant sessionExpiry = Instant.parse(login.get("expiresAt").asText());
        Instant accessExpiry = Instant.parse(login.get("accessTokenExpiresAt").asText());
        assertThat(Duration.between(clock.instant(), sessionExpiry)).isBetween(Duration.ofHours(8).minusMinutes(1), Duration.ofHours(8));
        assertThat(Duration.between(clock.instant(), accessExpiry)).isBetween(Duration.ofMinutes(9), Duration.ofMinutes(10));

        SignedJWT jwt = SignedJWT.parse(login.get("accessToken").asText());
        assertThat(jwt.getHeader().getAlgorithm().getName()).isEqualTo("RS256");
        assertThat(jwt.getHeader().getKeyID()).isNotBlank();
        assertThat(jwt.getJWTClaimsSet().getSubject()).isEqualTo(userId.toString());
        assertThat(jwt.getJWTClaimsSet().getStringClaim("sid")).isNotBlank();
        assertThat(login.get("refreshToken").asText()).doesNotContain(".");
        assertThat(introspectByOtherService(login.get("accessToken").asText())).isPresent();
    }

    @Test
    void expiredAccessTokenIsRefusedAndRefreshGivesANewOneWithRotation() throws Exception {
        JsonNode login = login();
        String access = login.get("accessToken").asText();
        String refresh1 = login.get("refreshToken").asText();

        clock.advance(Duration.ofMinutes(11));
        assertThat(probeAuthenticated(access)).isEqualTo(401);
        assertThat(introspectByOtherService(access)).isEmpty();

        MvcResult refreshed = refresh(refresh1);
        assertThat(refreshed.getResponse().getStatus()).isEqualTo(200);
        String access2 = body(refreshed).get("accessToken").asText();
        String refresh2 = body(refreshed).get("refreshToken").asText();
        assertThat(body(refreshed).get("expiresAt")).isEqualTo(login.get("expiresAt")); // session not extended
        assertThat(probeAuthenticated(access2)).isEqualTo(200);
        assertThat(introspectByOtherService(access2)).isPresent();

        // rotation: the used refresh token is dead, the new one works
        assertThat(refresh(refresh1).getResponse().getStatus()).isEqualTo(401);
        assertThat(refresh(refresh2).getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    void refreshNeverGoesPastTheAbsolute8HourSessionExpiry() throws Exception {
        JsonNode login = login();
        Instant sessionExpiry = Instant.parse(login.get("expiresAt").asText());
        String refreshToken = login.get("refreshToken").asText();

        // 7h55m in: the access token is cut at the session expiry, not now + 10 min
        clock.advance(Duration.ofHours(7).plusMinutes(55));
        MvcResult nearEnd = refresh(refreshToken);
        assertThat(nearEnd.getResponse().getStatus()).isEqualTo(200);
        assertThat(Instant.parse(body(nearEnd).get("accessTokenExpiresAt").asText()))
                .isEqualTo(Instant.parse(body(nearEnd).get("expiresAt").asText()));
        assertThat(Duration.between(sessionExpiry, Instant.parse(body(nearEnd).get("expiresAt").asText())).abs())
                .isLessThan(Duration.ofMillis(1));
        refreshToken = body(nearEnd).get("refreshToken").asText();

        clock.advance(Duration.ofMinutes(5).plusSeconds(1)); // 8h00m01s after login
        MvcResult late = refresh(refreshToken);
        assertThat(late.getResponse().getStatus()).isEqualTo(401);
        assertThat(body(late).get("code").asText()).isEqualTo("UNAUTHENTICATED");
    }

    @Test
    void refreshIsRefusedAfterLogoutDeactivationOrUnknownToken() throws Exception {
        JsonNode login = login();
        assertThat(logout(login.get("accessToken").asText())).isEqualTo(204);
        assertThat(refresh(login.get("refreshToken").asText()).getResponse().getStatus()).isEqualTo(401);

        JsonNode second = login();
        jdbc.update("UPDATE staff_user SET active = FALSE WHERE id = ?", userId);
        assertThat(refresh(second.get("refreshToken").asText()).getResponse().getStatus()).isEqualTo(401);

        assertThat(refresh("never-issued").getResponse().getStatus()).isEqualTo(401);
        MvcResult empty = mvc.perform(post("/api/identity/auth/refresh").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andReturn();
        assertThat(empty.getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void logoutWithRefreshTokenOnlyEndsTheSessionEverywhere() throws Exception {
        JsonNode login = login();
        String access = login.get("accessToken").asText();
        int status = mvc.perform(post("/api/identity/auth/logout").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("refreshToken", login.get("refreshToken").asText()))))
                .andReturn().getResponse().getStatus();
        assertThat(status).isEqualTo(204);
        assertThat(probeAuthenticated(access)).isEqualTo(401);
        awaitRefusedByOtherService(access);
    }

    @Test
    void tamperedAccessTokenIsRefusedEverywhere() throws Exception {
        String access = login().get("accessToken").asText();
        String[] parts = access.split("\\.");
        String payload = new String(java.util.Base64.getUrlDecoder().decode(parts[1]))
                .replace("\"sub\":\"" + userId + "\"", "\"sub\":\"1\"");
        assertThat(payload).contains("\"sub\":\"1\"");
        String forged = parts[0] + "." + java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes()) + "." + parts[2];
        assertThat(probeAuthenticated(forged)).isEqualTo(401);
        assertThat(introspectByOtherService(forged)).isEmpty();
    }

    @Test
    void revocationEventsGoThroughTheOutbox() throws Exception {
        JsonNode login = login();
        logout(login.get("accessToken").asText());
        org.awaitility.Awaitility.await().atMost(Duration.ofSeconds(10)).until(() -> jdbc.queryForObject(
                "SELECT COUNT(*) FROM outbox_event WHERE topic = 'identity.session.revoked' AND message_key = ? "
                        + "AND published_at IS NULL", Integer.class, userId.toString()) == 0);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM outbox_event WHERE topic = 'identity.session.revoked' "
                + "AND message_key = ?", Integer.class, userId.toString())).isEqualTo(1);
    }

    @Test
    void acAuth21_lostEventIsBoundedByX_identityRefusesAtOnceAndRefreshAfterTIsRefused() throws Exception {
        String admin = adminToken();
        JsonNode login = login();
        String access = login.get("accessToken").asText();
        assertThat(introspectByOtherService(access)).isPresent();
        try {
            otherService().pauseRevocationStream(); // the event never reaches this service

            assertThat(deactivate(admin, userId).getResponse().getStatus()).isEqualTo(200); // T
            assertThat(probeAuthenticated(access)).isEqualTo(401);                          // identity: immediately
            assertThat(introspectByOtherService(access)).isPresent();                       // other: not yet
            assertThat(refresh(login.get("refreshToken").asText()).getResponse().getStatus()).isEqualTo(401);

            clock.advance(OTHER_SERVICE_MAX_TOKEN_LIFETIME.plusSeconds(1));                 // past T + X
            assertThat(introspectByOtherService(access)).isEmpty();
        } finally {
            stopOtherService(); // the next test gets a fresh one
        }
    }

    @Test
    void acAuth15_identityUnavailable_tokensStillWorkElsewhere_refresh503_thenSameSessionContinues() throws Exception {
        JsonNode login = login();
        String access = login.get("accessToken").asText();
        String sessionId = SignedJWT.parse(access).getJWTClaimsSet().getStringClaim("sid");

        // a service whose JWKS endpoint (identity) is unreachable, started with the configured fallback keys
        Map<String, java.security.interfaces.RSAPublicKey> fallback = new java.util.HashMap<>();
        for (com.nimbusds.jose.jwk.JWK jwk : com.nimbusds.jose.jwk.JWKSet.parse(
                send(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/.well-known/jwks.json"), null)
                        .getResponse().getContentAsString()).getKeys()) {
            fallback.put(jwk.getKeyID(), jwk.toRSAKey().toRSAPublicKey());
        }
        OtherService cutOff = newOtherService("http://localhost:1/.well-known/jwks.json", fallback);
        OtherService noKeys = newOtherService("http://localhost:1/.well-known/jwks.json", Map.of());
        try {
            assertThat(cutOff.introspector().introspect(access)).isPresent();
            // no key at all -> cannot verify -> 503, not 401
            org.assertj.core.api.Assertions.assertThatThrownBy(() -> noKeys.introspector().introspect(access))
                    .isInstanceOf(com.outingco.common.exception.ServiceUnavailableException.class);

            // identity's database down: token expires, refresh -> 503 (session untouched)
            org.mockito.Mockito.doThrow(new org.springframework.dao.DataAccessResourceFailureException("down"))
                    .when(sessionRepository).findByRefreshTokenHashForUpdate(org.mockito.ArgumentMatchers.anyString());
            clock.advance(Duration.ofMinutes(11));
            assertThat(cutOff.introspector().introspect(access)).isEmpty();
            MvcResult down = refresh(login.get("refreshToken").asText());
            assertThat(down.getResponse().getStatus()).isEqualTo(503);
            assertThat(body(down).get("code").asText()).isEqualTo("SERVICE_UNAVAILABLE");

            // identity back: refresh works, same session continues everywhere
            org.mockito.Mockito.reset(sessionRepository);
            MvcResult back = refresh(login.get("refreshToken").asText());
            assertThat(back.getResponse().getStatus()).isEqualTo(200);
            String access2 = body(back).get("accessToken").asText();
            assertThat(SignedJWT.parse(access2).getJWTClaimsSet().getStringClaim("sid")).isEqualTo(sessionId);
            assertThat(cutOff.introspector().introspect(access2)).isPresent();
            assertThat(probeAuthenticated(access2)).isEqualTo(200);
        } finally {
            cutOff.stop();
            noKeys.stop();
        }
    }

    @Test
    void reuseOfRotatedRefreshTokenAfterGraceRevokesTheWholeSession() throws Exception {
        JsonNode login = login();
        String refresh1 = login.get("refreshToken").asText();
        JsonNode second = body(refresh(refresh1));
        String access2 = second.get("accessToken").asText();
        String sessionId = SignedJWT.parse(access2).getJWTClaimsSet().getStringClaim("sid");

        clock.advance(Duration.ofSeconds(11)); // past the 10 s grace for concurrent tabs
        assertThat(refresh(refresh1).getResponse().getStatus()).isEqualTo(401);

        assertThat(refresh(second.get("refreshToken").asText()).getResponse().getStatus()).isEqualTo(401);
        assertThat(probeAuthenticated(access2)).isEqualTo(401);
        awaitRefusedByOtherService(access2);
        assertThat(jdbc.queryForObject("SELECT revoke_reason FROM auth_session WHERE id = ?", String.class, sessionId))
                .isEqualTo("REFRESH_REUSE");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM audit_log WHERE session_id = ? AND reason = 'REFRESH_REUSE'",
                Integer.class, sessionId)).isEqualTo(1);
    }

    @Test
    void concurrentLogoutAndRefreshNeverLeaveAUsableToken() throws Exception {
        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            for (int i = 0; i < 5; i++) {
                JsonNode login = login();
                String refreshToken = login.get("refreshToken").asText();
                String sessionId = SignedJWT.parse(login.get("accessToken").asText()).getJWTClaimsSet().getStringClaim("sid");
                java.util.concurrent.CountDownLatch start = new java.util.concurrent.CountDownLatch(1);
                var refreshed = pool.submit(() -> { start.await(); return refresh(refreshToken); });
                var loggedOut = pool.submit(() -> {
                    start.await();
                    return mvc.perform(post("/api/identity/auth/logout").contentType(MediaType.APPLICATION_JSON)
                            .content(json.writeValueAsString(Map.of("refreshToken", refreshToken)))).andReturn();
                });
                start.countDown();
                MvcResult r = refreshed.get();
                MvcResult l = loggedOut.get();
                assertThat(l.getResponse().getStatus()).isEqualTo(204);
                assertThat(r.getResponse().getStatus()).isIn(200, 401);
                if (r.getResponse().getStatus() == 200) {
                    // refresh won the lock: logout then found nothing with the old token -> end the session via the new one
                    String access = body(r).get("accessToken").asText();
                    logout(access);
                    assertThat(probeAuthenticated(access)).isEqualTo(401);
                    assertThat(refresh(body(r).get("refreshToken").asText()).getResponse().getStatus()).isEqualTo(401);
                }
                assertThat(jdbc.queryForObject("SELECT revoked_at IS NOT NULL FROM auth_session WHERE id = ?",
                        Boolean.class, sessionId)).isTrue();
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void reuseWithinGraceWindowIsRefusedButTheSessionStaysUsable() throws Exception {
        JsonNode login = login();
        String refresh1 = login.get("refreshToken").asText();
        JsonNode second = body(refresh(refresh1)); // tab A wins
        String access2 = second.get("accessToken").asText();

        clock.advance(Duration.ofSeconds(3)); // tab B presents the old token within the 10 s grace
        assertThat(refresh(refresh1).getResponse().getStatus()).isEqualTo(401);

        assertThat(probeAuthenticated(access2)).isEqualTo(200);
        assertThat(introspectByOtherService(access2)).isPresent();
        MvcResult third = refresh(second.get("refreshToken").asText());
        assertThat(third.getResponse().getStatus()).isEqualTo(200);
        assertThat(jdbc.queryForObject("SELECT revoked_at IS NULL FROM auth_session WHERE id = ?", Boolean.class,
                SignedJWT.parse(access2).getJWTClaimsSet().getStringClaim("sid"))).isTrue();
    }
}
