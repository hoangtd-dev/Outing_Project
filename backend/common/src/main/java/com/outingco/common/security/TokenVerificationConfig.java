package com.outingco.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.outingco.common.security.revocation.RevocationDenylist;
import com.outingco.common.security.revocation.RevocationStreamConsumer;
import com.outingco.common.security.session.JwtSessionIntrospector;
import com.outingco.common.security.session.OutingSecurityProperties;
import com.outingco.common.security.session.SessionIntrospector;
import com.outingco.common.security.token.AccessTokenVerifier;
import com.outingco.common.security.token.JwksPublicKeyResolver;
import com.outingco.common.security.token.RsaKeys;
import java.security.interfaces.RSAPublicKey;
import java.time.Clock;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Offline token verification for every service that does not provide its own {@link SessionIntrospector}
 * (identity-service does: it has the database). Imported by CommonAutoConfiguration, so the class-level condition is
 * evaluated after the service's own beans.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnMissingBean(SessionIntrospector.class)
public class TokenVerificationConfig {

    @Bean
    public JwksPublicKeyResolver jwksPublicKeyResolver(RestClient.Builder restClientBuilder,
                                                       OutingSecurityProperties properties,
                                                       ObjectProvider<Clock> clock) {
        OutingSecurityProperties.Jwt jwt = properties.getJwt();
        Map<String, RSAPublicKey> fallback = new LinkedHashMap<>();
        RsaKeys.parseList(jwt.getFallbackPublicKeys()).forEach((kid, value) -> fallback.put(kid, RsaKeys.publicKey(value)));
        return new JwksPublicKeyResolver(restClientBuilder, jwt.getJwksUri(), fallback, jwt.getJwksRefreshInterval(),
                jwt.getJwksMinRefetchInterval(), jwt.getJwksTimeout(), clock.getIfAvailable(Clock::systemUTC));
    }

    @Bean
    public RevocationDenylist revocationDenylist(OutingSecurityProperties properties, ObjectProvider<Clock> clock) {
        return new RevocationDenylist(entryTtl(properties), clock.getIfAvailable(Clock::systemUTC));
    }

    @Bean
    public RevocationStreamConsumer revocationStreamConsumer(KafkaProperties kafkaProperties,
                                                             RevocationDenylist denylist, ObjectMapper objectMapper,
                                                             OutingSecurityProperties properties,
                                                             @Value("${spring.application.name:service}") String appName,
                                                             ObjectProvider<Clock> clock) {
        OutingSecurityProperties.Revocation revocation = properties.getRevocation();
        validateReplay(properties);
        return new RevocationStreamConsumer(kafkaProperties.buildConsumerProperties(null), appName + "-revocation",
                denylist, objectMapper, entryTtl(properties), revocation.getPollTimeout(),
                revocation.getRetryBackoff(), clock.getIfAvailable(Clock::systemUTC));
    }

    @Bean
    public SessionIntrospector jwtSessionIntrospector(JwksPublicKeyResolver keys, RevocationDenylist denylist,
                                                      OutingSecurityProperties properties, ObjectProvider<Clock> clock) {
        OutingSecurityProperties.Jwt jwt = properties.getJwt();
        AccessTokenVerifier verifier = new AccessTokenVerifier(keys, jwt.getIssuer(), jwt.getClockSkew(),
                jwt.getMaxTokenLifetime(), clock.getIfAvailable(Clock::systemUTC));
        return new JwtSessionIntrospector(verifier, denylist);
    }

    /**
     * Fail fast on settings that would let a revoked token be forgotten while still valid: the replay window (= denylist
     * TTL) must cover max-token-lifetime + skew, and the topic retention must cover the replay window.
     */
    static void validateReplay(OutingSecurityProperties properties) {
        OutingSecurityProperties.Jwt jwt = properties.getJwt();
        Duration replay = entryTtl(properties);
        if (jwt.getMaxTokenLifetime().isNegative() || jwt.getMaxTokenLifetime().isZero() || jwt.getClockSkew().isNegative()) {
            throw new IllegalStateException("outingco.security.jwt.max-token-lifetime must be > 0 and clock-skew >= 0");
        }
        if (replay.compareTo(jwt.getMaxTokenLifetime().plus(jwt.getClockSkew())) < 0) {
            throw new IllegalStateException("revocation replay window " + replay + " is shorter than max-token-lifetime + skew");
        }
        if (properties.getRevocation().getTopicRetention().compareTo(replay) < 0) {
            throw new IllegalStateException("outingco.security.revocation.topic-retention "
                    + properties.getRevocation().getTopicRetention() + " must be >= replay window " + replay);
        }
    }

    /** A token passing verification is at most max-lifetime old (+ skew on both clocks). */
    static Duration entryTtl(OutingSecurityProperties properties) {
        OutingSecurityProperties.Jwt jwt = properties.getJwt();
        return jwt.getMaxTokenLifetime().plus(jwt.getClockSkew().multipliedBy(2));
    }
}
