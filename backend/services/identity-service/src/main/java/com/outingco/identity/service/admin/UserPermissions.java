package com.outingco.identity.service.admin;

import com.outingco.common.security.Permission;

/** Permissions used by the S11 operations (file 03 §2). */
public final class UserPermissions {

    public static final Permission STAFF_USERS_VIEW = new Permission("User", "Staff users", "View");
    /** Used for both deactivate and reactivate (A-51). */
    public static final Permission STAFF_USERS_DEACTIVATE = new Permission("User", "Staff users", "Deactivate");
    public static final Permission LOGIN_ACCOUNTS_DELETE = new Permission("User", "Login accounts", "Delete");

    private UserPermissions() {
    }
}
