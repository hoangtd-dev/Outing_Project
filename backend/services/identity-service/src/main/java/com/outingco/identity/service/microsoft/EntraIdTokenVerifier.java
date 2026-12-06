package com.outingco.identity.service.microsoft;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

/**
 * Verifies a Microsoft Entra ID ID token (signature against the tenant JWKS, issuer, audience, expiry - configured in
 * the decoder) and returns the {@code oid} claim as External ID.
 *
 * <p>Assumption pending Q82: External ID = {@code oid} (object id of the user in the organisation tenant: immutable,
 * unique in the tenant, visible to admins in Entra admin centre) - satisfies A-210. Email/UPN is never used (A-203).
 */
public class EntraIdTokenVerifier implements MicrosoftIdTokenVerifier {

    private static final Logger log = LoggerFactory.getLogger(EntraIdTokenVerifier.class);
    static final String EXTERNAL_ID_CLAIM = "oid";
    static final String TENANT_CLAIM = "tid";

    private final JwtDecoder decoder;
    private final String tenantId;

    public EntraIdTokenVerifier(JwtDecoder decoder, String tenantId) {
        this.decoder = decoder;
        this.tenantId = tenantId;
    }

    @Override
    public Optional<String> verifyAndGetExternalId(String idToken) {
        if (idToken == null || idToken.isBlank()) {
            return Optional.empty();
        }
        try {
            Jwt jwt = decoder.decode(idToken);
            if (!tenantId.equalsIgnoreCase(jwt.getClaimAsString(TENANT_CLAIM))) {
                return Optional.empty();
            }
            String oid = jwt.getClaimAsString(EXTERNAL_ID_CLAIM);
            return oid == null || oid.isBlank() ? Optional.empty() : Optional.of(oid);
        } catch (JwtException ex) {
            log.info("Microsoft ID token rejected: {}", ex.getClass().getSimpleName());
            return Optional.empty();
        }
    }
}
