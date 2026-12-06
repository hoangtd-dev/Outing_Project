package com.outingco.identity.it;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.outingco.common.security.revocation.RevocationDenylist;
import com.outingco.common.security.revocation.RevocationStreamConsumer;
import com.outingco.common.security.session.AuthenticatedUser;
import com.outingco.common.security.session.JwtSessionIntrospector;
import com.outingco.common.security.token.AccessTokenVerifier;
import com.outingco.common.security.token.JwksPublicKeyResolver;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.client.RestClient;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Integration tests against real MySQL and Kafka (Testcontainers, no H2). One container each for the whole run; each
 * test class gets its own database (fresh Flyway + seed) through {@link #registerDatabase}. Skipped when Docker is
 * unavailable. {@link #otherService()} is the exact path the 5 other services use: JWKS fetched from this running
 * identity-service + denylist fed by the real Kafka topics.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
@Import(IdentityIntegrationTestBase.TestBeans.class)
public abstract class IdentityIntegrationTestBase {

    /** Max time to wait for a revocation event to reach the simulated other service. */
    protected static final Duration EVENT_WAIT = Duration.ofSeconds(15);
    /** X of the simulated other service (= production default JWT_MAX_TOKEN_LIFETIME). */
    protected static final Duration OTHER_SERVICE_MAX_TOKEN_LIFETIME = Duration.ofMinutes(10);
    protected static final String BOOTSTRAP_EMAIL = "bootstrap.admin@test.outingco";
    protected static final String BOOTSTRAP_PASSWORD = "Bootstrap-Pa55word";
    private static final String ROOT_PASSWORD = "it-root";
    private static MySQLContainer<?> mysql;
    private static KafkaContainer kafka;
    private static OtherService otherService;

    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper json;
    @Autowired protected JdbcTemplate jdbc;
    @Autowired protected TestData data;
    @Autowired protected MutableClock clock;
    @LocalServerPort protected int port;

    @TestConfiguration
    static class TestBeans {
        @Bean
        @Primary
        MutableClock mutableClock() {
            return new MutableClock();
        }

        @Bean
        TestData testData(com.outingco.identity.repository.StaffUserRepository users,
                          com.outingco.identity.repository.LoginAccountRepository accounts,
                          com.outingco.identity.repository.RoleRepository roles,
                          com.outingco.identity.repository.AppPermissionRepository permissions,
                          org.springframework.security.crypto.password.PasswordEncoder encoder,
                          org.springframework.transaction.PlatformTransactionManager txManager) {
            return new TestData(users, accounts, roles, permissions, encoder,
                    new org.springframework.transaction.support.TransactionTemplate(txManager));
        }
    }

    /**
     * Started before each test's own setup so it only sees events of this test class: its replay starts at its own
     * start (test DBs are recreated per class, so user ids repeat across classes; production never reuses ids).
     */
    @org.junit.jupiter.api.BeforeEach
    void startOtherService() {
        otherService();
    }

    @AfterEach
    void resetClock() {
        clock.reset();
    }

    @AfterAll
    static void stopOtherService() {
        if (otherService != null) {
            otherService.stop();
            otherService = null;
        }
    }

    private static synchronized KafkaContainer kafka() {
        if (kafka == null) {
            kafka = new KafkaContainer("apache/kafka:3.8.0").withEnv("KAFKA_AUTO_CREATE_TOPICS_ENABLE", "false");
            kafka.start();
        }
        return kafka;
    }

    private static synchronized MySQLContainer<?> mysql() {
        if (mysql == null) {
            mysql = new MySQLContainer<>("mysql:8.4").withUsername("root").withPassword(ROOT_PASSWORD);
            mysql.start();
        }
        return mysql;
    }

    protected static void registerDatabase(DynamicPropertyRegistry registry, String database) {
        MySQLContainer<?> container = mysql();
        String serverUrl = "jdbc:mysql://" + container.getHost() + ":" + container.getMappedPort(3306) + "/";
        try (Connection connection = DriverManager.getConnection(serverUrl, "root", ROOT_PASSWORD)) {
            connection.createStatement().execute("CREATE DATABASE IF NOT EXISTS " + database);
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
        registry.add("spring.datasource.url", () -> serverUrl + database);
        registry.add("spring.datasource.username", () -> "root");
        registry.add("spring.datasource.password", () -> ROOT_PASSWORD);
        KafkaContainer broker = kafka();
        registry.add("spring.kafka.bootstrap-servers", broker::getBootstrapServers);
        registry.add("outingco.auth.bootstrap-admin.email", () -> BOOTSTRAP_EMAIL);
        registry.add("outingco.auth.bootstrap-admin.password", () -> BOOTSTRAP_PASSWORD);
        registry.add("outingco.auth.bcrypt-strength", () -> "10");
    }

    // ---- HTTP helpers ------------------------------------------------------------------------------------------

    protected MvcResult loginLocal(String email, String password) throws Exception {
        return mvc.perform(post("/api/identity/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("loginEmail", email, "password", password)))).andReturn();
    }

    protected MvcResult loginRaw(String body) throws Exception {
        return mvc.perform(post("/api/identity/auth/login").contentType(MediaType.APPLICATION_JSON).content(body)).andReturn();
    }

    protected String token(String email, String password) throws Exception {
        MvcResult result = loginLocal(email, password);
        if (result.getResponse().getStatus() != 200) {
            throw new AssertionError("login failed: " + result.getResponse().getContentAsString());
        }
        return body(result).get("accessToken").asText();
    }

    protected MvcResult loginMicrosoft(String idToken) throws Exception {
        return mvc.perform(post("/api/identity/auth/login/microsoft").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("idToken", idToken)))).andReturn();
    }

    protected int logout(String token) throws Exception {
        return send(post("/api/identity/auth/logout"), token).getResponse().getStatus();
    }

    protected MvcResult refresh(String refreshToken) throws Exception {
        return mvc.perform(post("/api/identity/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("refreshToken", refreshToken)))).andReturn();
    }

    protected MvcResult me(String token) throws Exception {
        return send(get("/api/identity/me"), token);
    }

    protected int probeAuthenticated(String token) throws Exception {
        return send(get("/api/identity/auth-probe/authenticated"), token).getResponse().getStatus();
    }

    protected int probePermission(String token) throws Exception {
        return send(get("/api/identity/auth-probe/permission"), token).getResponse().getStatus();
    }

    protected MvcResult deactivate(String token, Long userId) throws Exception {
        return send(post("/api/identity/users/" + userId + "/deactivate"), token);
    }

    protected MvcResult reactivate(String token, Long userId) throws Exception {
        return send(post("/api/identity/users/" + userId + "/reactivate"), token);
    }

    protected MvcResult deleteAccount(String token, Long userId, Long accountId) throws Exception {
        return send(delete("/api/identity/users/" + userId + "/login-accounts/" + accountId), token);
    }

    protected MvcResult send(MockHttpServletRequestBuilder request, String token) throws Exception {
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return mvc.perform(request).andReturn();
    }

    protected JsonNode body(MvcResult result) throws Exception {
        return json.readTree(result.getResponse().getContentAsString());
    }

    /** A simulated other service (client, venue, ...) wired exactly like TokenVerificationConfig. */
    protected synchronized OtherService otherService() {
        if (otherService == null || otherService.port != port) {
            stopOtherService();
            otherService = newOtherService("http://localhost:" + port + "/.well-known/jwks.json", Map.of());
        }
        return otherService;
    }

    /** An extra simulated service with its own JWKS location / fallback keys; the caller must stop it. */
    protected OtherService newOtherService(String jwksUri, Map<String, java.security.interfaces.RSAPublicKey> fallback) {
        return new OtherService(port, jwksUri, fallback, kafka().getBootstrapServers(), json, clock);
    }

    /** Other services refuse the token once the revocation event arrived. */
    protected void awaitRefusedByOtherService(String token) {
        org.awaitility.Awaitility.await().atMost(EVENT_WAIT)
                .until(() -> otherService().introspector().introspect(token).isEmpty());
    }

    protected Optional<AuthenticatedUser> introspectByOtherService(String token) {
        return otherService().introspector().introspect(token);
    }

    protected static final class OtherService {
        private final int port;
        private final JwksPublicKeyResolver keys;
        private final RevocationStreamConsumer consumer;
        private final JwtSessionIntrospector introspector;

        OtherService(int port, String jwksUri, Map<String, java.security.interfaces.RSAPublicKey> fallback,
                     String bootstrapServers, ObjectMapper json, java.time.Clock clock) {
            this.port = port;
            keys = new JwksPublicKeyResolver(RestClient.builder(), jwksUri, fallback, Duration.ofMinutes(5),
                    Duration.ZERO, Duration.ofSeconds(2), clock);
            keys.start();
            RevocationDenylist denylist = new RevocationDenylist(Duration.ofMinutes(20), clock);
            // replay window 0: only events published after this instance started
            consumer = new RevocationStreamConsumer(Map.of("bootstrap.servers", bootstrapServers), "it-other-service",
                    denylist, json, Duration.ZERO, Duration.ofMillis(200), Duration.ofMillis(500), clock);
            consumer.start();
            // no clock skew so expiry tests are exact
            introspector = new JwtSessionIntrospector(new AccessTokenVerifier(keys, "outingco-identity", Duration.ZERO,
                    OTHER_SERVICE_MAX_TOKEN_LIFETIME, clock), denylist);
        }

        public JwtSessionIntrospector introspector() {
            return introspector;
        }

        /** Simulates the Kafka consumer of this service being stopped/lagging. */
        public void pauseRevocationStream() {
            consumer.stop();
        }

        public void stop() {
            consumer.stop();
            keys.stop();
        }
    }

    protected int auditCount(String action, String targetId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM audit_log WHERE action = ? AND target_id = ?",
                Integer.class, action, targetId);
    }
}
