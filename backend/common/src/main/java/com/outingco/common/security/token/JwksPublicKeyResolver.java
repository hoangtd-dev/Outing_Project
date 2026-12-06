package com.outingco.common.security.token;

import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Public keys of identity-service for every other service. Keys come from the public JWKS endpoint, fetched at start,
 * refreshed periodically, and refreshed in the background when a token names an unknown {@code kid} (rate limited).
 * Statically configured fallback keys are always accepted, so verification keeps working if identity-service is down
 * at start. Lookups never perform I/O: identity-service is never called on the request path.
 */
public class JwksPublicKeyResolver implements PublicKeyResolver, SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(JwksPublicKeyResolver.class);

    private final RestClient restClient;
    private final String jwksUri;
    private final Map<String, RSAPublicKey> fallbackKeys;
    private final Duration refreshInterval;
    private final Duration minRefetchInterval;
    private final Clock clock;
    private final AtomicBoolean refreshQueued = new AtomicBoolean();
    private volatile Map<String, RSAPublicKey> fetchedKeys = Map.of();
    private volatile Instant lastAttempt = Instant.EPOCH;
    private volatile ScheduledExecutorService scheduler;

    public JwksPublicKeyResolver(RestClient.Builder builder, String jwksUri, Map<String, RSAPublicKey> fallbackKeys,
                                 Duration refreshInterval, Duration minRefetchInterval, Duration timeout, Clock clock) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(timeout);
        requestFactory.setReadTimeout(timeout);
        this.restClient = builder.requestFactory(requestFactory).build();
        this.jwksUri = jwksUri;
        this.fallbackKeys = Map.copyOf(fallbackKeys);
        this.refreshInterval = refreshInterval;
        this.minRefetchInterval = minRefetchInterval;
        this.clock = clock;
    }

    @Override
    public Optional<RSAPublicKey> find(String keyId) {
        RSAPublicKey key = fetchedKeys.get(keyId);
        return Optional.ofNullable(key != null ? key : fallbackKeys.get(keyId));
    }

    @Override
    public boolean hasAnyKey() {
        return !fetchedKeys.isEmpty() || !fallbackKeys.isEmpty();
    }

    @Override
    public void onUnknownKey(String keyId) {
        ScheduledExecutorService executor = scheduler;
        if (executor == null || clock.instant().isBefore(lastAttempt.plus(minRefetchInterval))) {
            return;
        }
        if (refreshQueued.compareAndSet(false, true)) {
            executor.execute(() -> {
                try {
                    refresh();
                } finally {
                    refreshQueued.set(false);
                }
            });
        }
    }

    /** Fetches the JWKS now. On failure the previously known keys stay in use. */
    public boolean refresh() {
        lastAttempt = clock.instant();
        try {
            String body = restClient.get().uri(jwksUri).retrieve().body(String.class);
            Map<String, RSAPublicKey> keys = new HashMap<>();
            for (JWK jwk : JWKSet.parse(body).getKeys()) {
                if (jwk instanceof RSAKey rsa && jwk.getKeyID() != null
                        && (jwk.getKeyUse() == null || KeyUse.SIGNATURE.equals(jwk.getKeyUse()))) {
                    keys.put(jwk.getKeyID(), rsa.toRSAPublicKey());
                }
            }
            fetchedKeys = Map.copyOf(keys);
            log.debug("JWKS refreshed from {}: {}", jwksUri, keys.keySet());
            return true;
        } catch (Exception ex) {
            log.warn("JWKS refresh from {} failed ({}); keeping {} known key(s) and {} fallback key(s)",
                    jwksUri, ex.getClass().getSimpleName(), fetchedKeys.size(), fallbackKeys.size());
            return false;
        }
    }

    @Override
    public void start() {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "jwks-refresh");
            thread.setDaemon(true);
            return thread;
        });
        refresh();
        scheduler.scheduleWithFixedDelay(this::refresh, refreshInterval.toMillis(), refreshInterval.toMillis(),
                TimeUnit.MILLISECONDS);
    }

    @Override
    public void stop() {
        ScheduledExecutorService executor = scheduler;
        scheduler = null;
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    @Override
    public boolean isRunning() {
        return scheduler != null;
    }
}
