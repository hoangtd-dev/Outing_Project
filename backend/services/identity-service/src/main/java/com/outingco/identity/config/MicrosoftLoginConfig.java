package com.outingco.identity.config;

import com.outingco.identity.service.microsoft.EntraIdTokenVerifier;
import com.outingco.identity.service.microsoft.MicrosoftIdTokenVerifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * Microsoft Entra ID token verification. While tenant/client id are not configured (Q82/Q84 pending), Microsoft
 * login always fails with the generic message (AUTH-08) instead of failing the service start.
 */
@Configuration
public class MicrosoftLoginConfig {

    private static final Logger log = LoggerFactory.getLogger(MicrosoftLoginConfig.class);

    @Bean
    public MicrosoftIdTokenVerifier microsoftIdTokenVerifier(AuthProperties properties) {
        AuthProperties.Microsoft ms = properties.getMicrosoft();
        if (!ms.isConfigured()) {
            log.warn("Microsoft login is not configured (MICROSOFT_TENANT_ID / MICROSOFT_CLIENT_ID); it will always fail");
            return idToken -> java.util.Optional.empty();
        }
        String authority = ms.getAuthorityBaseUrl() + "/" + ms.getTenantId();
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(authority + "/discovery/v2.0/keys").build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(authority + "/v2.0"),
                jwt -> jwt.getAudience() != null && jwt.getAudience().contains(ms.getClientId())
                        ? OAuth2TokenValidatorResult.success()
                        : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "wrong audience", null))));
        return new EntraIdTokenVerifier(decoder, ms.getTenantId());
    }

}
