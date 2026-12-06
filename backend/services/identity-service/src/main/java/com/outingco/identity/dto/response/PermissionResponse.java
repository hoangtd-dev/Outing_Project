package com.outingco.identity.dto.response;

/** T03-5 STUB (tester): system-defined permission view (file 03 §3.4, UM-07). Read-only. */
public record PermissionResponse(Long id, String resource, String feature, String action, String description) {
}
