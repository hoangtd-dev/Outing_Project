package com.outingco.identity.entity;

import java.util.Locale;
import java.util.regex.Pattern;

/** A-19: emails are trimmed and compared case-insensitively. */
public final class EmailAddresses {

    public static final int MAX_LENGTH = 254;
    private static final Pattern FORMAT = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private EmailAddresses() {
    }

    /** @return trimmed + lower-cased value used for matching and uniqueness, or null for null input */
    public static String normalize(String raw) {
        return raw == null ? null : raw.trim().toLowerCase(Locale.ROOT);
    }

    /** Format check used for A-213 (audit stores the login email only when it is a well-formed email). */
    public static boolean isWellFormed(String value) {
        return value != null && value.length() <= MAX_LENGTH && FORMAT.matcher(value).matches();
    }
}
