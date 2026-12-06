package com.outingco.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.outingco.common.security.session.OutingSecurityProperties;
import com.outingco.common.security.session.SessionIntrospector;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.client.RestClient;

/** Startup fail-fast of the revocation replay settings (topic retention must cover the replay window). */
class TokenVerificationConfigStartupTest {

    @Configuration
    @EnableConfigurationProperties(OutingSecurityProperties.class)
    @Import(TokenVerificationConfig.class)
    static class Wiring {
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(Wiring.class)
            .withBean(RestClient.Builder.class, RestClient::builder)
            .withBean(KafkaProperties.class, KafkaProperties::new)
            .withBean(ObjectMapper.class, ObjectMapper::new)
            .withPropertyValues("spring.application.name=demo",
                    "outingco.security.jwt.jwks-uri=http://localhost:1/.well-known/jwks.json",
                    "outingco.security.jwt.jwks-timeout=PT0.2S");

    @Test
    void defaultsStart() {
        runner.run(context -> assertThat(context).hasNotFailed().hasSingleBean(SessionIntrospector.class));
    }

    @Test
    void retentionShorterThanReplayWindowFailsAtStartup() {
        runner.withPropertyValues("outingco.security.revocation.topic-retention=PT5M")
                .run(context -> assertThat(context).hasFailed().getFailure()
                        .rootCause().hasMessageContaining("topic-retention"));
    }

    @Test
    void nonPositiveMaxLifetimeFailsAtStartup() {
        runner.withPropertyValues("outingco.security.jwt.max-token-lifetime=PT0S")
                .run(context -> assertThat(context).hasFailed().getFailure()
                        .rootCause().hasMessageContaining("max-token-lifetime"));
    }
}
