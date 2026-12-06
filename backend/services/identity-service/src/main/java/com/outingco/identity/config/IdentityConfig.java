package com.outingco.identity.config;

import com.outingco.common.security.session.OutingSecurityProperties;
import com.outingco.common.security.token.AccessTokenVerifier;
import com.outingco.identity.service.token.SigningKeyRing;
import java.time.Clock;
import java.time.Duration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(AuthProperties.class)
public class IdentityConfig {

    /** One-way, salted, adaptive hash (NFR-01). */
    @Bean
    public PasswordEncoder passwordEncoder(AuthProperties properties) {
        return new BCryptPasswordEncoder(properties.getBcryptStrength());
    }

    /** Injected so session expiry (A-206) can be tested without waiting. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    /** identity-service verifies its own tokens with its own key ring (no JWKS fetch, no denylist: it has the DB). */
    @Bean
    public AccessTokenVerifier accessTokenVerifier(SigningKeyRing keyRing, AuthProperties properties,
                                                   OutingSecurityProperties security, Clock clock) {
        AuthProperties.Jwt jwt = properties.getJwt();
        Duration bound = security.getJwt().getMaxTokenLifetime();
        if (jwt.getAccessTokenTtl().compareTo(bound) > 0) {
            // Fail fast: the other services would refuse every token, and X (A-218) would be meaningless.
            throw new IllegalStateException("ACCESS_TOKEN_TTL " + jwt.getAccessTokenTtl()
                    + " exceeds JWT_MAX_TOKEN_LIFETIME " + bound + " (X, A-218). Lower ACCESS_TOKEN_TTL.");
        }
        // +1 s: iat/exp are whole seconds
        return new AccessTokenVerifier(keyRing, jwt.getIssuer(), jwt.getClockSkew(),
                jwt.getAccessTokenTtl().plus(Duration.ofSeconds(1)), clock);
    }
}
