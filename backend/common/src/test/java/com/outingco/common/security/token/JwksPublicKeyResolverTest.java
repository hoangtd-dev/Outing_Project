package com.outingco.common.security.token;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class JwksPublicKeyResolverTest {

    private static final TestTokens.Key K1 = TestTokens.newKey("k1");
    private static final TestTokens.Key K2 = TestTokens.newKey("k2");
    private static final TestTokens.Key FALLBACK = TestTokens.newKey("fb");

    private final AtomicReference<String> jwks = new AtomicReference<>(TestTokens.jwks(K1));
    private final AtomicInteger fetches = new AtomicInteger();
    private HttpServer server;
    private JwksPublicKeyResolver resolver;

    @AfterEach
    void stop() {
        if (resolver != null) {
            resolver.stop();
        }
        if (server != null) {
            server.stop(0);
        }
    }

    private String startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/.well-known/jwks.json", exchange -> {
            fetches.incrementAndGet();
            byte[] body = jwks.get().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        return "http://localhost:" + server.getAddress().getPort() + "/.well-known/jwks.json";
    }

    private JwksPublicKeyResolver resolver(String uri, Duration minRefetch) {
        resolver = new JwksPublicKeyResolver(RestClient.builder(), uri, Map.of("fb", FALLBACK.publicKey()),
                Duration.ofHours(1), minRefetch, Duration.ofSeconds(2), Clock.systemUTC());
        resolver.start();
        return resolver;
    }

    @Test
    void loadsKeysAtStartAndPicksUpARotatedKeyInTheBackgroundOnUnknownKid() throws IOException {
        JwksPublicKeyResolver keys = resolver(startServer(), Duration.ZERO);
        assertThat(keys.find("k1")).contains(K1.publicKey());
        assertThat(keys.find("k2")).isEmpty();

        // identity rotates: publishes k2 (and still k1)
        jwks.set(TestTokens.jwks(K1, K2));
        keys.onUnknownKey("k2");
        await().atMost(Duration.ofSeconds(5)).until(() -> keys.find("k2").isPresent());

        // k1 retired
        jwks.set(TestTokens.jwks(K2));
        assertThat(keys.refresh()).isTrue();
        assertThat(keys.find("k1")).isEmpty();
        assertThat(keys.find("fb")).contains(FALLBACK.publicKey());
    }

    @Test
    void unknownKidRefreshesAreRateLimited() throws IOException {
        JwksPublicKeyResolver keys = resolver(startServer(), Duration.ofMinutes(5));
        int afterStart = fetches.get();
        for (int i = 0; i < 20; i++) {
            keys.onUnknownKey("forged-" + i);
        }
        assertThat(fetches.get()).isEqualTo(afterStart);
    }

    @Test
    void identityDownAtStartFallsBackToConfiguredKeys() {
        JwksPublicKeyResolver keys = resolver("http://localhost:1/.well-known/jwks.json", Duration.ZERO);
        assertThat(keys.find("fb")).contains(FALLBACK.publicKey());
        assertThat(keys.find("k1")).isEmpty();
        assertThat(keys.refresh()).isFalse();
        assertThat(keys.hasAnyKey()).isTrue();
    }

    @Test
    void identityDownAndNoFallbackMeansNoKeyAtAll() {
        resolver = new JwksPublicKeyResolver(RestClient.builder(), "http://localhost:1/.well-known/jwks.json", Map.of(),
                Duration.ofHours(1), Duration.ZERO, Duration.ofSeconds(1), Clock.systemUTC());
        resolver.start();
        assertThat(resolver.hasAnyKey()).isFalse();
    }
}
