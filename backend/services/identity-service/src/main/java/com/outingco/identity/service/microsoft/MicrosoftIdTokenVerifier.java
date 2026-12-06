package com.outingco.identity.service.microsoft;

import java.util.Optional;

/**
 * Port to Microsoft identity (UM-03.1). Implementations verify the token issued by Microsoft for this application
 * and return the External ID of the signed-in account (A-210). Any rejection/cancel/error yields empty (AUTH-08).
 */
@FunctionalInterface
public interface MicrosoftIdTokenVerifier {

    Optional<String> verifyAndGetExternalId(String idToken);
}
