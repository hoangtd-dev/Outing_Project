package com.outingco.common.config;

import com.outingco.common.audit.SecurityAuditorAware;
import com.outingco.common.exception.GlobalExceptionHandler;
import com.outingco.common.security.CommonSecurityConfig;
import com.outingco.common.security.TokenVerificationConfig;
import com.outingco.common.security.revocation.IdentityTopicsConfig;
import com.outingco.common.security.probe.AuthProbeController;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Registered via META-INF/spring/...AutoConfiguration.imports so every service gets the shared platform pieces. */
@AutoConfiguration
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@Import({GlobalExceptionHandler.class, CommonSecurityConfig.class, TokenVerificationConfig.class,
        IdentityTopicsConfig.class, AuthProbeController.class})
public class CommonAutoConfiguration {

    @Bean
    public AuditorAware<String> auditorAware() {
        return new SecurityAuditorAware();
    }
}
