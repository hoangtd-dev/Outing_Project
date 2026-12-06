package com.outingco.identity.dto.response;

import com.outingco.identity.entity.LoginMethod;
import java.time.Instant;

/** T03-4 STUB (tester): login account view. Never carries a password or its hash (BR-1, NF-01). */
public record LoginAccountResponse(Long id, Long userId, LoginMethod loginMethod, String loginEmail,
                                   String externalId, Instant createdAt) {
}
