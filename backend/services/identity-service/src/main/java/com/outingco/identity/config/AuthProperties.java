package com.outingco.identity.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** {@code outingco.auth.*}: session, access tokens, password hashing, bootstrap admin and Microsoft settings. */
@ConfigurationProperties(prefix = "outingco.auth")
public class AuthProperties {

    /** Absolute session lifetime from login, never extended (A-206). Default 8 hours. */
    private Duration sessionDuration = Duration.ofHours(8);
    /** BCrypt cost factor. */
    private int bcryptStrength = 12;
    private final Jwt jwt = new Jwt();
    private final BootstrapAdmin bootstrapAdmin = new BootstrapAdmin();
    private final Microsoft microsoft = new Microsoft();

    public Duration getSessionDuration() { return sessionDuration; }
    public void setSessionDuration(Duration sessionDuration) { this.sessionDuration = sessionDuration; }
    public int getBcryptStrength() { return bcryptStrength; }
    public void setBcryptStrength(int bcryptStrength) { this.bcryptStrength = bcryptStrength; }
    public Jwt getJwt() { return jwt; }
    public BootstrapAdmin getBootstrapAdmin() { return bootstrapAdmin; }
    public Microsoft getMicrosoft() { return microsoft; }

    /** Access tokens (JWT RS256) verified offline by every service. */
    public static class Jwt {
        /** {@code iss} claim; services must be configured with the same value. */
        private String issuer = "outingco-identity";
        /**
         * Access-token lifetime. Bounds how long a token stays usable in other services when a revocation event cannot
         * reach them. Never extends past the session's absolute expiry (A-206). Services' max-token-lifetime must be >=.
         */
        private Duration accessTokenTtl = Duration.ofMinutes(10);
        /** Signing keys {@code kid:base64-PKCS8[,kid:base64-PKCS8]} (env JWT_SIGNING_KEYS). All are published in JWKS. */
        private String signingKeys;
        /** Key used to sign new tokens; optional when exactly one key is configured. */
        private String activeKeyId;
        /** Test/dev only: generate a throw-away key when none is configured (tokens die with the process). */
        private boolean allowEphemeralKey = false;
        private Duration clockSkew = Duration.ofSeconds(30);
        /**
         * A rotated-out refresh token presented again within this window is refused (401) without ending the session:
         * typically two tabs refreshing at the same moment. After it, reuse revokes the whole session.
         */
        private Duration refreshReuseGrace = Duration.ofSeconds(10);

        public Duration getRefreshReuseGrace() { return refreshReuseGrace; }
        public void setRefreshReuseGrace(Duration refreshReuseGrace) { this.refreshReuseGrace = refreshReuseGrace; }
        public String getIssuer() { return issuer; }
        public void setIssuer(String issuer) { this.issuer = issuer; }
        public Duration getAccessTokenTtl() { return accessTokenTtl; }
        public void setAccessTokenTtl(Duration accessTokenTtl) { this.accessTokenTtl = accessTokenTtl; }
        public String getSigningKeys() { return signingKeys; }
        public void setSigningKeys(String signingKeys) { this.signingKeys = signingKeys; }
        public String getActiveKeyId() { return activeKeyId; }
        public void setActiveKeyId(String activeKeyId) { this.activeKeyId = activeKeyId; }
        public boolean isAllowEphemeralKey() { return allowEphemeralKey; }
        public void setAllowEphemeralKey(boolean allowEphemeralKey) { this.allowEphemeralKey = allowEphemeralKey; }
        public Duration getClockSkew() { return clockSkew; }
        public void setClockSkew(Duration clockSkew) { this.clockSkew = clockSkew; }

        @Override
        public String toString() {
            return "Jwt[issuer=" + issuer + ", accessTokenTtl=" + accessTokenTtl + ", activeKeyId=" + activeKeyId
                    + ", signingKeys=***]";
        }
    }

    /** A-211: provided at deployment (env), required only on first initialisation. No defaults for credentials. */
    public static class BootstrapAdmin {
        private String email;
        private String password;
        private String firstName = "System";
        private String lastName = "Administrator";

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }

        @Override
        public String toString() {
            return "BootstrapAdmin[email=" + email + ", password=***]";
        }
    }

    /** Microsoft Entra ID (UM-03.1). Microsoft login is disabled while tenant/client id are blank (Q82, Q84). */
    public static class Microsoft {
        private String tenantId;
        private String clientId;
        /** Override for tests/sovereign clouds; default derives from tenant id. */
        private String authorityBaseUrl = "https://login.microsoftonline.com";

        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }
        public String getClientId() { return clientId; }
        public void setClientId(String clientId) { this.clientId = clientId; }
        public String getAuthorityBaseUrl() { return authorityBaseUrl; }
        public void setAuthorityBaseUrl(String authorityBaseUrl) { this.authorityBaseUrl = authorityBaseUrl; }

        public boolean isConfigured() {
            return tenantId != null && !tenantId.isBlank() && clientId != null && !clientId.isBlank();
        }
    }
}
