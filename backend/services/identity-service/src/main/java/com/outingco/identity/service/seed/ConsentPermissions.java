package com.outingco.identity.service.seed;

import com.outingco.common.security.Permission;
import java.util.List;

/** T13-4 STUB (tester): catalogue entries for Client / Consents (root §3.3, 13 §2). Grants by T12-0. */
public final class ConsentPermissions {

    public static final Permission CONSENTS_VIEW = new Permission("Client", "Consents", "View");
    public static final Permission CONSENTS_EDIT = new Permission("Client", "Consents", "Edit");

    private ConsentPermissions() {
    }

    /** All Client / Consents permissions: View, Edit. */
    public static List<Permission> all() {
        throw new UnsupportedOperationException("T13-4 not implemented");
    }
}
