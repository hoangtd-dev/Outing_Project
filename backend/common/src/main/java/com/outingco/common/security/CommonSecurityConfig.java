package com.outingco.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.outingco.common.exception.ErrorCode;
import com.outingco.common.security.session.OutingSecurityProperties;
import com.outingco.common.security.session.SecurityErrorWriter;
import com.outingco.common.security.session.SessionAuthenticationFilter;
import com.outingco.common.security.session.SessionIntrospector;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * Stateless security shared by all services (SVC-01..05). Each request's access token is resolved by the
 * {@link SessionIntrospector} in {@link SessionAuthenticationFilter}: offline JWT + Kafka-fed denylist in every service
 * ({@link TokenVerificationConfig}), signature + live database check in identity-service.
 *
 * <p>Results: 401 UNAUTHENTICATED, 403 PERMISSION_DENIED, 404 NOT_FOUND, 503 SERVICE_UNAVAILABLE.
 */
@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties(OutingSecurityProperties.class)
public class CommonSecurityConfig {

    static final String[] PUBLIC_PATHS = {
            "/actuator/health/**", "/actuator/info", "/api/*/ping", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html"
    };

    @Bean
    @ConditionalOnMissingBean(SecurityFilterChain.class)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http, SessionIntrospector introspector,
                                                          OutingSecurityProperties properties,
                                                          ObjectMapper objectMapper) throws Exception {
        List<String> publicPaths = allPublicPaths(properties);
        RequestMatcher publicMatcher = new OrRequestMatcher(
                publicPaths.stream().<RequestMatcher>map(AntPathRequestMatcher::new).toList());
        SecurityErrorWriter errorWriter = new SecurityErrorWriter(objectMapper);

        http.csrf(csrf -> csrf.disable())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new SessionAuthenticationFilter(introspector, publicMatcher, errorWriter),
                        AnonymousAuthenticationFilter.class)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) -> errorWriter.write(req, res, ErrorCode.UNAUTHENTICATED))
                        .accessDeniedHandler((req, res, e) -> errorWriter.write(req, res, ErrorCode.PERMISSION_DENIED)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(publicMatcher).permitAll()
                        .anyRequest().authenticated());
        return http.build();
    }

    @Bean("permissionChecker")
    @ConditionalOnMissingBean(PermissionChecker.class)
    public PermissionChecker permissionChecker() {
        return new AuthorityPermissionChecker();
    }

    static List<String> allPublicPaths(OutingSecurityProperties properties) {
        return new ArrayList<>(Stream.concat(Stream.of(PUBLIC_PATHS), properties.getPublicPaths().stream()).toList());
    }
}
