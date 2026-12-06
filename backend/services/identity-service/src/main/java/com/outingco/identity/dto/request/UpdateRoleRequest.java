package com.outingco.identity.dto.request;

/**
 * T03-5 STUB (tester): rename/edit role body (file 03 §3.3). Same validation as {@link CreateRoleRequest}:
 * name required, <= 64; description optional, <= 255. Permissions are not edited here (T03-6).
 */
public record UpdateRoleRequest(String name, String description) {
}
