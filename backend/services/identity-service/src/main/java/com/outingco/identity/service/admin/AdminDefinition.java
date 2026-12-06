package com.outingco.identity.service.admin;

import com.outingco.common.security.Permission;
import java.util.List;

/** Glossary "Admin" / A-48: minimum effective permissions (names match seed §3.2). */
public final class AdminDefinition {

    public static final List<Permission> MINIMUM_PERMISSIONS = List.of(
            new Permission("Role", "Roles & permissions", "Grant"),
            new Permission("Role", "Roles & permissions", "Assign"),
            new Permission("User", "Staff users", "Create"),
            new Permission("User", "Staff users", "Edit"),
            new Permission("User", "Staff users", "Deactivate"),
            new Permission("User", "Login accounts", "Create"));

    public static final List<String> MINIMUM_AUTHORITIES =
            MINIMUM_PERMISSIONS.stream().map(Permission::toAuthority).toList();

    private AdminDefinition() {
    }
}
