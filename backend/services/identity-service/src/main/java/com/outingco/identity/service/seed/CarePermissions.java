package com.outingco.identity.service.seed;

import com.outingco.common.security.Permission;
import java.util.List;

/** T13-1 STUB (tester): catalogue entries for Client / Care information (root §3.3, 13 §2). Grants by T12-0. */
public final class CarePermissions {

    public static final Permission CARE_INFORMATION_VIEW = new Permission("Client", "Care information", "View");
    public static final Permission CARE_INFORMATION_EDIT = new Permission("Client", "Care information", "Edit");

    private CarePermissions() {
    }

    /** All Client / Care information permissions: View, Edit. */
    public static List<Permission> all() {
        throw new UnsupportedOperationException("T13-1 not implemented");
    }
}
