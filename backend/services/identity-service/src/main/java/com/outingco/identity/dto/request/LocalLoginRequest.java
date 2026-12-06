package com.outingco.identity.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Local login (UM-03). Deliberately no bean validation: missing fields get the same generic failure as any other
 * failure (AUTH-09, intended exception to GEN-07). Password is never trimmed (A-208) and never printed.
 */
public record LocalLoginRequest(
        @Schema(description = "Login email; trimmed and matched case-insensitively", example = "an@example.com")
        String loginEmail,
        @Schema(description = "Password, compared exactly (not trimmed)", format = "password")
        String password) {

    @Override
    public String toString() {
        return "LocalLoginRequest[loginEmail=" + loginEmail + ", password=***]";
    }
}
