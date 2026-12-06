package com.outingco.identity.dto.response;

import com.outingco.identity.entity.LoginMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;

/** UM-10 / UM-11 / AUTH-13: the caller's own profile and effective permissions. Never contains a password. */
public record MeResponse(
        Long userId,
        String firstName,
        String lastName,
        String email,
        LocalDate dateOfBirth,
        String phone,
        List<RoleSummary> roles,
        List<LoginAccountSummary> loginAccounts,
        @Schema(description = "Login account used to open the current session") Long currentLoginAccountId,
        @Schema(description = "Union of permissions of all assigned non-deleted roles, without duplicates")
        List<PermissionResponse> effectivePermissions) {

    public record RoleSummary(Long id, String name) {
    }

    public record LoginAccountSummary(Long id, LoginMethod loginMethod, String loginEmail) {
    }

    public record PermissionResponse(String resource, String feature, String action) {
    }
}
