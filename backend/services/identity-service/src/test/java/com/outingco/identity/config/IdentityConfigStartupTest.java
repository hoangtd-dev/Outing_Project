package com.outingco.identity.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.outingco.common.security.session.OutingSecurityProperties;
import com.outingco.common.security.token.AccessTokenVerifier;
import com.outingco.identity.service.token.SigningKeyRing;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/** Startup fail-fast: ACCESS_TOKEN_TTL must not exceed JWT_MAX_TOKEN_LIFETIME (X, A-218). */
class IdentityConfigStartupTest {

    @Configuration
    @EnableConfigurationProperties(OutingSecurityProperties.class)
    @Import({IdentityConfig.class, SigningKeyRing.class})
    static class Wiring {
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(Wiring.class)
            .withPropertyValues("outingco.auth.jwt.allow-ephemeral-key=true");

    @Test
    void ttlWithinXStarts() {
        runner.withPropertyValues("outingco.auth.jwt.access-token-ttl=PT10M",
                        "outingco.security.jwt.max-token-lifetime=PT10M")
                .run(context -> assertThat(context).hasNotFailed().hasSingleBean(AccessTokenVerifier.class));
    }

    @Test
    void ttlAboveXFailsAtStartup() {
        runner.withPropertyValues("outingco.auth.jwt.access-token-ttl=PT20M",
                        "outingco.security.jwt.max-token-lifetime=PT10M")
                .run(context -> assertThat(context).hasFailed().getFailure()
                        .rootCause().hasMessageContaining("ACCESS_TOKEN_TTL"));
    }
}
