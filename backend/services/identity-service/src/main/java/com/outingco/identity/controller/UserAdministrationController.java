package com.outingco.identity.controller;

import com.outingco.identity.dto.response.UserStatusResponse;
import com.outingco.identity.service.UserAdministrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** S11 minimal admin operations (AUTH-27..30). */
@RestController
@RequestMapping("/api/identity/users/{userId}")
public class UserAdministrationController {

    private final UserAdministrationService service;

    public UserAdministrationController(UserAdministrationService service) {
        this.service = service;
    }

    @Operation(summary = "Deactivate a staff user and revoke all their sessions (needs User / Staff users / Deactivate)")
    @ApiResponse(responseCode = "200", description = "Deactivated")
    @ApiResponse(responseCode = "403", description = "PERMISSION_DENIED")
    @ApiResponse(responseCode = "404", description = "NOT_FOUND")
    @ApiResponse(responseCode = "409", description = "BUSINESS_RULE_VIOLATION: self, last Admin, already inactive")
    @PostMapping("/deactivate")
    public UserStatusResponse deactivate(@PathVariable Long userId) {
        return service.deactivate(userId);
    }

    @Operation(summary = "Reactivate a staff user; old sessions stay revoked (needs User / Staff users / Deactivate)")
    @ApiResponse(responseCode = "200", description = "Reactivated")
    @ApiResponse(responseCode = "403", description = "PERMISSION_DENIED")
    @ApiResponse(responseCode = "404", description = "NOT_FOUND")
    @ApiResponse(responseCode = "409", description = "BUSINESS_RULE_VIOLATION: already active")
    @PostMapping("/reactivate")
    public UserStatusResponse reactivate(@PathVariable Long userId) {
        return service.reactivate(userId);
    }

    @Operation(summary = "Delete a login account and revoke its sessions (needs User / Login accounts / Delete)")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "403", description = "PERMISSION_DENIED")
    @ApiResponse(responseCode = "404", description = "NOT_FOUND")
    @ApiResponse(responseCode = "409", description = "BUSINESS_RULE_VIOLATION: last Admin / own last account")
    @DeleteMapping("/login-accounts/{loginAccountId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLoginAccount(@PathVariable Long userId, @PathVariable Long loginAccountId) {
        service.deleteLoginAccount(userId, loginAccountId);
    }
}
