package com.outingco.common.security.token;

import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parses RSA keys given through environment variables. A key value is DER encoded and base64'd, with or without PEM
 * armour and line breaks (so it fits on one env line). Key lists use {@code kid:base64[,kid:base64...]}.
 */
public final class RsaKeys {

    private RsaKeys() {
    }

    /** PKCS#8 private key ({@code openssl pkcs8 -topk8 -nocrypt -outform DER | base64}). */
    public static RSAPrivateCrtKey privateKey(String value) {
        try {
            return (RSAPrivateCrtKey) KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der(value)));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Not a base64 PKCS#8 RSA private key", ex);
        }
    }

    /** X.509 SubjectPublicKeyInfo ({@code openssl pkey -pubout -outform DER | base64}). */
    public static RSAPublicKey publicKey(String value) {
        try {
            return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der(value)));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Not a base64 X.509 RSA public key", ex);
        }
    }

    public static RSAPublicKey publicKeyOf(RSAPrivateCrtKey privateKey) {
        try {
            return (RSAPublicKey) KeyFactory.getInstance("RSA")
                    .generatePublic(new RSAPublicKeySpec(privateKey.getModulus(), privateKey.getPublicExponent()));
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    /** @return kid -> raw key value, in declaration order; empty for a blank list */
    public static Map<String, String> parseList(String list) {
        Map<String, String> result = new LinkedHashMap<>();
        if (list == null || list.isBlank()) {
            return result;
        }
        for (String entry : list.split(",")) {
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            int colon = trimmed.indexOf(':');
            if (colon <= 0 || colon == trimmed.length() - 1) {
                throw new IllegalArgumentException("Key list entries must look like kid:base64");
            }
            String kid = trimmed.substring(0, colon).trim();
            if (result.put(kid, trimmed.substring(colon + 1)) != null) {
                throw new IllegalArgumentException("Duplicate key id " + kid);
            }
        }
        return result;
    }

    private static byte[] der(String value) {
        String body = value.replaceAll("-----(BEGIN|END) [A-Z ]+-----", "").replaceAll("\\s", "");
        return Base64.getDecoder().decode(body);
    }
}
