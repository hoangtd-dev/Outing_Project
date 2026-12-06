package com.outingco.common.security.token;

import java.security.interfaces.RSAPublicKey;
import java.util.Optional;

/** Source of the public keys that may have signed an access token, looked up by {@code kid}. Never blocks on I/O. */
public interface PublicKeyResolver {

    Optional<RSAPublicKey> find(String keyId);

    /** Called when a token names an unknown key: implementations may refresh in the background. Must not block. */
    default void onUnknownKey(String keyId) {
    }

    /** False when no key is known at all (JWKS never loaded and no fallback): verification is impossible -> 503. */
    default boolean hasAnyKey() {
        return true;
    }
}
