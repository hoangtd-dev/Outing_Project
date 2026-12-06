package com.outingco.common.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** GEN-06 / A-52: one error format and distinct codes for not found, denied, rule violation. */
class GlobalExceptionHandlerTest {

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new ThrowingController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void notFoundIsMappedTo404() throws Exception {
        mvc.perform(get("/t/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/t/not-found"));
    }

    @Test
    void permissionDeniedIsDistinctFromNotFound() throws Exception {
        mvc.perform(get("/t/denied"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("PERMISSION_DENIED"));
    }

    @Test
    void springAccessDeniedIsMappedToPermissionDenied() throws Exception {
        mvc.perform(get("/t/spring-denied"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("PERMISSION_DENIED"));
    }

    @Test
    void businessRuleViolationIsMappedTo409() throws Exception {
        mvc.perform(get("/t/rule"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("BUSINESS_RULE_VIOLATION"))
                .andExpect(jsonPath("$.message").value("Email already used"));
    }

    @Test
    void unexpectedErrorsNeverLeakDetails() throws Exception {
        mvc.perform(get("/t/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("Unexpected error"));
    }

    @RestController
    static class ThrowingController {
        @GetMapping("/t/not-found")
        void notFound() { throw new NotFoundException(); }

        @GetMapping("/t/denied")
        void denied() { throw new PermissionDeniedException(); }

        @GetMapping("/t/spring-denied")
        void springDenied() { throw new AccessDeniedException("no"); }

        @GetMapping("/t/rule")
        void rule() { throw new BusinessRuleException("Email already used"); }

        @GetMapping("/t/boom")
        void boom() { throw new IllegalStateException("secret internal detail"); }
    }
}
