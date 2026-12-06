package com.outingco.identity.controller;

import com.outingco.identity.service.token.SigningKeyRing;
import io.swagger.v3.oas.annotations.Operation;
import java.time.Duration;
import java.util.Map;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Public keys for offline access-token verification by the other services (public path, no secret inside). */
@RestController
public class JwksController {

    private final SigningKeyRing keyRing;

    public JwksController(SigningKeyRing keyRing) {
        this.keyRing = keyRing;
    }

    @Operation(summary = "JSON Web Key Set used to verify access tokens (RS256)")
    @GetMapping(value = "/.well-known/jwks.json", produces = "application/jwk-set+json")
    public ResponseEntity<Map<String, Object>> jwks() {
        return ResponseEntity.ok().cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)).cachePublic())
                .body(keyRing.publicJwks());
    }
}
