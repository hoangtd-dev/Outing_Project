package com.outingco.identity.dto.response;

import java.time.Instant;

/** T03-5 STUB (tester): role view (file 03 §3.3). */
public record RoleResponse(Long id, String name, String description, Instant createdAt, Instant lastChangedAt) {
}
