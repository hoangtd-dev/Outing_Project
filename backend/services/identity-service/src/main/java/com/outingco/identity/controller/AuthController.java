package com.outingco.identity.controller;

import com.outingco.common.exception.ErrorResponse;
import com.outingco.common.security.session.BearerTokens;
import com.outingco.identity.dto.request.LocalLoginRequest;
import com.outingco.identity.dto.request.LogoutRequest;
import com.outingco.identity.dto.request.MicrosoftLoginRequest;
import com.outingco.identity.dto.request.RefreshTokenRequest;
import com.outingco.identity.dto.response.LoginResponse;
import com.outingco.identity.service.AuthService;
import com.outingco.identity.service.session.IssuedSession;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Public endpoints (SVC-01 exemptions): login, refresh and logout. */
@RestController
@RequestMapping("/api/identity/auth")
public class AuthController {

    private static final String TOKEN_TYPE = "Bearer";
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Log in with a Local login account (UM-03)")
    @ApiResponse(responseCode = "200", description = "Session opened")
    @ApiResponse(responseCode = "401", description = "LOGIN_FAILED - one generic result for every failure",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/login")
    public LoginResponse loginLocal(@RequestBody LocalLoginRequest request) {
        return toResponse(authService.loginLocal(request.loginEmail(), request.password()));
    }

    @Operation(summary = "Log in with a Microsoft account, matched by External ID (UM-03.1)")
    @ApiResponse(responseCode = "200", description = "Session opened")
    @ApiResponse(responseCode = "401", description = "LOGIN_FAILED - generic",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/login/microsoft")
    public LoginResponse loginMicrosoft(@RequestBody MicrosoftLoginRequest request) {
        return toResponse(authService.loginMicrosoft(request.idToken()));
    }

    @Operation(summary = "Get a new access token for the session (refresh token is rotated). "
            + "Never extends the session's absolute expiry (A-206)")
    @ApiResponse(responseCode = "200", description = "New tokens")
    @ApiResponse(responseCode = "401", description = "UNAUTHENTICATED - session revoked/expired, user inactive, "
            + "login account deleted, or token unknown/already used: log in again",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "SERVICE_UNAVAILABLE - retry",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/refresh")
    public LoginResponse refresh(@RequestBody(required = false) RefreshTokenRequest request) {
        return toResponse(authService.refresh(request == null ? null : request.refreshToken()));
    }

    @Operation(summary = "End the current session (A-200), identified by the Bearer access token (may be expired) or "
            + "the refresh token in the body. Always succeeds, even for an already ended session")
    @ApiResponse(responseCode = "204", description = "Done")
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request, @RequestBody(required = false) LogoutRequest body) {
        authService.logout(BearerTokens.resolve(request), body == null ? null : body.refreshToken());
    }

    private static LoginResponse toResponse(IssuedSession session) {
        return new LoginResponse(session.accessToken(), TOKEN_TYPE, session.sessionExpiresAt(),
                session.accessTokenExpiresAt(), session.refreshToken());
    }
}
