package com.outingco.identity.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

/** Microsoft login (UM-03.1): ID token obtained by the frontend from Microsoft Entra ID for this application. */
public record MicrosoftLoginRequest(
        @Schema(description = "ID token issued by Microsoft Entra ID (JWT)")
        String idToken) {

    @Override
    public String toString() {
        return "MicrosoftLoginRequest[idToken=***]";
    }
}
