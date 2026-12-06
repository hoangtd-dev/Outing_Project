package com.outingco.common.security.session;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.outingco.common.exception.GlobalExceptionHandler;
import com.outingco.common.exception.ServiceUnavailableException;
import com.outingco.common.security.CommonSecurityConfig;
import com.outingco.common.security.probe.AuthProbeController;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Shared authentication of every service (SVC-01, SVC-03, SVC-05, SVC-07) with the identity check mocked.
 * AC-AUTH-13 (no/forged token), AC-AUTH-15 (identity unavailable -> 503, not 401), AC-AUTH-02 (403 without permission).
 */
@WebMvcTest(properties = {
        "spring.application.name=demo-service",
        "outingco.security.probe.base-path=/api/demo/auth-probe",
        "outingco.security.probe.permission=Client/Profiles/View"})
@ActiveProfiles("test")
@Import({CommonSecurityConfig.class, GlobalExceptionHandler.class, AuthProbeController.class,
        SecurityTestApplication.PingTestController.class})
class SessionAuthenticationFilterTest {

    private static final String AUTHENTICATED = "/api/demo/auth-probe/authenticated";
    private static final String PERMISSION = "/api/demo/auth-probe/permission";

    @Autowired
    private MockMvc mvc;

    @MockBean
    private SessionIntrospector introspector;

    @Test
    void requestWithoutTokenIsUnauthenticated() throws Exception {
        mvc.perform(get(AUTHENTICATED)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        verify(introspector, never()).introspect(anyString());
    }

    @Test
    void unknownOrForgedTokenIsUnauthenticated() throws Exception {
        when(introspector.introspect("forged")).thenReturn(Optional.empty());
        mvc.perform(get(AUTHENTICATED).header("Authorization", "Bearer forged"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void identityUnavailableIsServiceUnavailableNotUnauthenticated() throws Exception {
        when(introspector.introspect("tok")).thenThrow(new ServiceUnavailableException("down", null));
        mvc.perform(get(AUTHENTICATED).header("Authorization", "Bearer tok"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("SERVICE_UNAVAILABLE"));
    }

    @Test
    void unexpectedIntrospectionErrorAlsoFailsClosedWith503() throws Exception {
        when(introspector.introspect("tok")).thenThrow(new IllegalStateException("boom"));
        mvc.perform(get(AUTHENTICATED).header("Authorization", "Bearer tok"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void validSessionWithoutPermissionIsAuthenticatedButDenied() throws Exception {
        when(introspector.introspect("tok")).thenReturn(Optional.of(new AuthenticatedUser("7", "70", "s", Set.of())));
        mvc.perform(get(AUTHENTICATED).header("Authorization", "Bearer tok"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("7"));
        mvc.perform(get(PERMISSION).header("Authorization", "Bearer tok"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("PERMISSION_DENIED"));
    }

    @Test
    void validSessionWithPermissionIsAllowed() throws Exception {
        when(introspector.introspect("tok")).thenReturn(
                Optional.of(new AuthenticatedUser("7", "70", "s", Set.of("Client/Profiles/View"))));
        mvc.perform(get(PERMISSION).header("Authorization", "Bearer tok"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("demo-service"));
    }

    @Test
    void publicPathsAreNeverIntrospectedSoTheyWorkWhenIdentityIsDown() throws Exception {
        mvc.perform(get("/api/test/ping").header("Authorization", "Bearer whatever")).andExpect(status().isOk());
        verify(introspector, never()).introspect(anyString());
    }
}
