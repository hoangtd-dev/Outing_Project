package com.outingco.identity.service.seed;

import com.outingco.common.security.Permission;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Root §3.1 / §3.2 seed: system-defined permission catalogue and the 6 default roles with their default grants.
 * Scope Own/All (A-25, Q15) is not modelled here; "(Own)" grants are seeded as the plain permission.
 */
public final class DefaultSeedCatalog {

    public static final String ADMINISTRATOR = "Administrator";
    public static final String CASE_MANAGER = "Case manager";
    public static final String COORDINATOR = "Outing coordinator";
    public static final String RISK_ASSESSOR = "Risk assessor";
    public static final String DRIVER = "Driver";
    public static final String APPROVER = "Approver";

    private static final String C = "Create";
    private static final String V = "View";
    private static final String E = "Edit";
    private static final String D = "Delete";
    private static final String X = "Deactivate";

    private final Map<String, List<String>> actionsByFeature = new LinkedHashMap<>();
    private final Map<String, List<Permission>> grantsByRole = new LinkedHashMap<>();
    private final Map<String, String> roleDescriptions = new LinkedHashMap<>();

    public static final DefaultSeedCatalog INSTANCE = new DefaultSeedCatalog();

    private DefaultSeedCatalog() {
        role(ADMINISTRATOR, "Manages staff users, login accounts, roles, permissions, service prices, email templates and groups");
        role(CASE_MANAGER, "Looks after clients, registers and books clients onto outings");
        role(COORDINATOR, "Events/sessions, venues, bookings, attendance, routes, session emails");
        role(RISK_ASSESSOR, "Risk assessment templates and venue risk assessments");
        role(DRIVER, "Views assigned routes and records pick-ups");
        role(APPROVER, "Approves session emails");

        feature("User", "Staff users", List.of(C, V, E, X, D),
                all(ADMINISTRATOR), only(CASE_MANAGER, V), only(COORDINATOR, V));
        feature("User", "Login accounts", List.of(C, V, D), all(ADMINISTRATOR));
        feature("Role", "Roles & permissions", List.of(C, V, E, D, "Grant", "Assign"), all(ADMINISTRATOR));
        feature("Client", "Profiles", List.of(C, V, E, X, D, "Reassign"),
                all(ADMINISTRATOR), only(CASE_MANAGER, C, V, E, X), only(COORDINATOR, V), only(DRIVER, V));
        feature("Client", "Sensitive data", List.of(V),
                all(ADMINISTRATOR), only(CASE_MANAGER, V), only(COORDINATOR, V), only(DRIVER, V));
        feature("Price", "Service prices", List.of(C, V, E, X, D),
                all(ADMINISTRATOR), only(CASE_MANAGER, V), only(COORDINATOR, V));
        feature("Venue", "Venues", List.of(C, V, E, D, X, "Sync"),
                all(ADMINISTRATOR), only(CASE_MANAGER, V), only(COORDINATOR, C, V, E, X), only(RISK_ASSESSOR, V),
                only(DRIVER, V));
        feature("RiskTemplate", "Templates & questions", List.of(C, V, E, X, D),
                only(ADMINISTRATOR, V), only(COORDINATOR, V), all(RISK_ASSESSOR));
        feature("RiskAssessment", "Assessments", List.of(C, V, D, X, "Answer", "Publish"),
                only(ADMINISTRATOR, V), only(COORDINATOR, V), all(RISK_ASSESSOR));
        feature("Event", "Events", List.of(C, V, E, D),
                only(ADMINISTRATOR, V), only(CASE_MANAGER, V), all(COORDINATOR));
        feature("Session", "Sessions", List.of(C, V, E, D, "Publish", "Start", "Complete", "Cancel"),
                only(ADMINISTRATOR, V), only(CASE_MANAGER, V), all(COORDINATOR), only(DRIVER, V), only(APPROVER, V));
        feature("Booking", "Bookings", List.of(C, V, E, D, "Cancel", "Promote"),
                only(ADMINISTRATOR, V), only(CASE_MANAGER, C, V, E, "Cancel"), all(COORDINATOR));
        feature("Booking", "Attendance", List.of("Check-in", "Check-out", "Mark absent"), all(COORDINATOR));
        feature("Route", "Routes & stops", List.of(C, V, E, D, "Optimise", "Start", "Pick-up", "Skip stop"),
                only(ADMINISTRATOR, V), all(COORDINATOR), only(DRIVER, V, "Start", "Pick-up", "Skip stop"));
        feature("Feedback", "Feedback", List.of(C, V, E, D, "Edit after Completed"),
                all(ADMINISTRATOR), only(CASE_MANAGER, V), only(COORDINATOR, C, V, E, D));
        feature("Notification", "Email templates", List.of(C, V, E, D), all(ADMINISTRATOR), only(COORDINATOR, V));
        feature("Notification", "Email groups", List.of(C, V, E, D, "Manage members"),
                all(ADMINISTRATOR), only(COORDINATOR, V), only(APPROVER, V));
        feature("Notification", "Session emails", List.of(C, V, E, D, "Approve", "Send", "Retry"),
                only(ADMINISTRATOR, V), only(COORDINATOR, C, V, E, D, "Send", "Retry"), only(APPROVER, V, "Approve"));
    }

    /** Every system-defined permission, in a stable order. */
    public List<Permission> permissions() {
        List<Permission> result = new ArrayList<>();
        actionsByFeature.forEach((key, actions) -> {
            String[] rf = key.split("\u0000");
            actions.forEach(action -> result.add(new Permission(rf[0], rf[1], action)));
        });
        return Collections.unmodifiableList(result);
    }

    public List<String> roleNames() {
        return List.copyOf(roleDescriptions.keySet());
    }

    public String roleDescription(String roleName) {
        return roleDescriptions.get(roleName);
    }

    public List<Permission> defaultGrants(String roleName) {
        return List.copyOf(grantsByRole.getOrDefault(roleName, List.of()));
    }

    private void role(String name, String description) {
        roleDescriptions.put(name, description);
        grantsByRole.put(name, new ArrayList<>());
    }

    private record Grant(String role, List<String> actions) {
    }

    private static Grant all(String role) {
        return new Grant(role, null);
    }

    private static Grant only(String role, String... actions) {
        return new Grant(role, List.of(actions));
    }

    private void feature(String resource, String feature, List<String> actions, Grant... grants) {
        actionsByFeature.put(resource + "\u0000" + feature, actions);
        for (Grant grant : grants) {
            List<String> granted = grant.actions() == null ? actions : grant.actions();
            for (String action : granted) {
                if (!actions.contains(action)) {
                    throw new IllegalStateException("Seed grant of unknown action " + resource + "/" + feature + "/" + action);
                }
                grantsByRole.get(grant.role()).add(new Permission(resource, feature, action));
            }
        }
    }
}
