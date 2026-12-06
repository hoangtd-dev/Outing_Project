package com.outingco.identity;

import static org.assertj.core.api.Assertions.assertThat;

import com.outingco.identity.it.IdentityIntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Context-load test against real MySQL (Testcontainers, no H2). Skipped when Docker is unavailable. */
class IdentityServiceApplicationTests extends IdentityIntegrationTestBase {

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registerDatabase(registry, "it_context");
    }

    @Test
    void contextLoads() {
        assertThat(port).isPositive();
    }
}
