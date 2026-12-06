package com.outingco.identity.service.seed;

import com.outingco.common.security.Permission;
import java.util.List;

/** T12-1 STUB (tester): catalogue entries for Worker / * (root §3.3, 12 §2). Grants are delivered by T12-0. */
public final class WorkerPermissions {

    public static final Permission CREDENTIAL_TYPES_CREATE = new Permission("Worker", "Credential types", "Create");
    public static final Permission CREDENTIAL_TYPES_VIEW = new Permission("Worker", "Credential types", "View");
    public static final Permission CREDENTIAL_TYPES_EDIT = new Permission("Worker", "Credential types", "Edit");
    public static final Permission CREDENTIAL_TYPES_DEACTIVATE = new Permission("Worker", "Credential types", "Deactivate");
    public static final Permission CREDENTIAL_TYPES_DELETE = new Permission("Worker", "Credential types", "Delete");

    private WorkerPermissions() {
    }

    /** All Worker permissions: Credential types C V E X D; Credentials C V E D, Verify. */
    public static List<Permission> all() {
        throw new UnsupportedOperationException("T12-1 not implemented");
    }
}
