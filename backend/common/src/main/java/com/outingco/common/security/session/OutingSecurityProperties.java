package com.outingco.common.security.session;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** {@code outingco.security.*} - shared authentication settings of every service. */
@ConfigurationProperties(prefix = "outingco.security")
public class OutingSecurityProperties {

    /** Extra paths that do not require a session (e.g. login/logout/refresh/JWKS in identity-service). */
    private List<String> publicPaths = new ArrayList<>();
    private final Jwt jwt = new Jwt();
    private final Revocation revocation = new Revocation();

    public List<String> getPublicPaths() { return publicPaths; }
    public void setPublicPaths(List<String> publicPaths) { this.publicPaths = publicPaths; }
    public Jwt getJwt() { return jwt; }
    public Revocation getRevocation() { return revocation; }

    /** Offline verification of identity-service access tokens. */
    public static class Jwt {
        /** Expected {@code iss}; must equal identity-service's {@code outingco.auth.jwt.issuer}. */
        private String issuer = "outingco-identity";
        /** Public JWKS endpoint of identity-service. Fetched at start and periodically, never per request. */
        private String jwksUri = "http://localhost:8081/.well-known/jwks.json";
        private Duration jwksRefreshInterval = Duration.ofMinutes(5);
        /** Minimum delay between background refreshes triggered by tokens naming an unknown kid. */
        private Duration jwksMinRefetchInterval = Duration.ofSeconds(30);
        private Duration jwksTimeout = Duration.ofSeconds(3);
        /** Optional pre-configured public keys {@code kid:base64-X509[,...]}, used when JWKS cannot be fetched. */
        private String fallbackPublicKeys;
        private Duration clockSkew = Duration.ofSeconds(30);
        /**
         * X (A-218): longest access-token lifetime accepted ({@code exp - iat}), hence the maximum time a revoked token
         * can still be accepted here if its revocation event is late or lost. Tokens issued with a longer TTL are
         * refused, so a misconfigured identity TTL cannot break the bound. Also the denylist TTL / replay window.
         */
        private Duration maxTokenLifetime = Duration.ofMinutes(10);

        public String getIssuer() { return issuer; }
        public void setIssuer(String issuer) { this.issuer = issuer; }
        public String getJwksUri() { return jwksUri; }
        public void setJwksUri(String jwksUri) { this.jwksUri = jwksUri; }
        public Duration getJwksRefreshInterval() { return jwksRefreshInterval; }
        public void setJwksRefreshInterval(Duration v) { this.jwksRefreshInterval = v; }
        public Duration getJwksMinRefetchInterval() { return jwksMinRefetchInterval; }
        public void setJwksMinRefetchInterval(Duration v) { this.jwksMinRefetchInterval = v; }
        public Duration getJwksTimeout() { return jwksTimeout; }
        public void setJwksTimeout(Duration jwksTimeout) { this.jwksTimeout = jwksTimeout; }
        public String getFallbackPublicKeys() { return fallbackPublicKeys; }
        public void setFallbackPublicKeys(String v) { this.fallbackPublicKeys = v; }
        public Duration getClockSkew() { return clockSkew; }
        public void setClockSkew(Duration clockSkew) { this.clockSkew = clockSkew; }
        public Duration getMaxTokenLifetime() { return maxTokenLifetime; }
        public void setMaxTokenLifetime(Duration v) { this.maxTokenLifetime = v; }
    }

    /** Local denylist fed by the identity revocation topics. */
    public static class Revocation {
        private Duration pollTimeout = Duration.ofMillis(500);
        private Duration retryBackoff = Duration.ofSeconds(2);
        private int topicPartitions = 3;
        private short topicReplicationFactor = 1;
        /** Kafka retention of the identity revocation topics; must exceed {@code jwt.max-token-lifetime}. */
        private Duration topicRetention = Duration.ofDays(1);

        public Duration getPollTimeout() { return pollTimeout; }
        public void setPollTimeout(Duration pollTimeout) { this.pollTimeout = pollTimeout; }
        public Duration getRetryBackoff() { return retryBackoff; }
        public void setRetryBackoff(Duration retryBackoff) { this.retryBackoff = retryBackoff; }
        public int getTopicPartitions() { return topicPartitions; }
        public void setTopicPartitions(int topicPartitions) { this.topicPartitions = topicPartitions; }
        public short getTopicReplicationFactor() { return topicReplicationFactor; }
        public void setTopicReplicationFactor(short v) { this.topicReplicationFactor = v; }
        public Duration getTopicRetention() { return topicRetention; }
        public void setTopicRetention(Duration topicRetention) { this.topicRetention = topicRetention; }
    }
}
