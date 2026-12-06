package com.outingco.common.security;

import java.util.Objects;

/**
 * GEN-08 permission triple {@code Resource / Feature / Action} (root §3.2), e.g. {@code Venue / Venues / Create}.
 * Authority string form: {@code "Venue/Venues/Create"}.
 */
public record Permission(String resource, String feature, String action) {

    private static final String SEPARATOR = "/";

    public Permission {
        Objects.requireNonNull(resource, "resource");
        Objects.requireNonNull(feature, "feature");
        Objects.requireNonNull(action, "action");
    }

    public String toAuthority() {
        return resource + SEPARATOR + feature + SEPARATOR + action;
    }
}
