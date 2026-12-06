package com.outingco.identity.dto.request;

import com.outingco.identity.entity.LoginMethod;

/**
 * T03-4 STUB (tester): create login account body (file 03 §3.2). Validation to be added by the developer:
 * loginMethod required; loginEmail required, email format, <= 254 (AC-UM-45); password required for LOCAL and
 * forbidden for MICROSOFT; externalId required for MICROSOFT (A-56) and forbidden for LOCAL. Method-dependent errors
 * must be reported on the field ("password" / "externalId"), e.g. via a class-level constraint.
 */
public record CreateLoginAccountRequest(LoginMethod loginMethod, String loginEmail, String password,
                                        String externalId) {
}
