package com.outingco.identity.service.seed;

import com.outingco.common.security.Permission;
import com.outingco.identity.config.AuthProperties;
import com.outingco.identity.entity.AppPermission;
import com.outingco.identity.entity.EmailAddresses;
import com.outingco.identity.entity.LockoutGuard;
import com.outingco.identity.entity.LoginAccount;
import com.outingco.identity.entity.Role;
import com.outingco.identity.entity.SeedMarker;
import com.outingco.identity.entity.StaffUser;
import com.outingco.identity.repository.AppPermissionRepository;
import com.outingco.identity.repository.LockoutGuardRepository;
import com.outingco.identity.repository.LoginAccountRepository;
import com.outingco.identity.repository.RoleRepository;
import com.outingco.identity.repository.SeedMarkerRepository;
import com.outingco.identity.repository.StaffUserRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seed (AUTH-23..26, A-211), idempotent:
 * <ul>
 *   <li>permission catalogue: missing system-defined permissions are added; never granted automatically to existing
 *       roles (Q87 pending);</li>
 *   <li>each default role is created once, together with its default grants, and remembered in {@code seed_marker};
 *       a re-run never recreates a renamed/deleted role nor touches grants changed by admins;</li>
 *   <li>the bootstrap Admin (Local login) is created once from deployment-time credentials; a re-run never recreates
 *       or resets it. Missing credentials on first initialisation fail the start-up with a clear message.</li>
 * </ul>
 */
@Service
public class DefaultDataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DefaultDataSeeder.class);
    static final String ROLE_MARKER_PREFIX = "role:";
    static final String BOOTSTRAP_ADMIN_MARKER = "bootstrap-admin";
    /** T03-10 STUB (tester): marker of the one-off A-369 grant to Outing coordinator on existing installations. */
    public static final String A369_COORDINATOR_GRANT_MARKER = "grant:A-369-coordinator";

    private final DefaultSeedCatalog catalog = DefaultSeedCatalog.INSTANCE;
    private final AppPermissionRepository permissions;
    private final RoleRepository roles;
    private final StaffUserRepository users;
    private final LoginAccountRepository accounts;
    private final SeedMarkerRepository markers;
    private final LockoutGuardRepository guard;
    private final PasswordEncoder passwordEncoder;
    private final AuthProperties properties;
    private final Clock clock;

    public DefaultDataSeeder(AppPermissionRepository permissions, RoleRepository roles, StaffUserRepository users,
                             LoginAccountRepository accounts, SeedMarkerRepository markers, LockoutGuardRepository guard,
                             PasswordEncoder passwordEncoder, AuthProperties properties, Clock clock) {
        this.permissions = permissions;
        this.roles = roles;
        this.users = users;
        this.accounts = accounts;
        this.markers = markers;
        this.guard = guard;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
        this.clock = clock;
    }

    @Transactional
    public void seed() {
        // Serialises concurrent replicas starting at the same time.
        guard.lock(LockoutGuard.SINGLETON_ID).orElseThrow(() -> new IllegalStateException("lockout_guard row missing"));
        Instant now = clock.instant();
        Map<Permission, AppPermission> catalogue = ensurePermissionCatalogue(now);
        ensureDefaultRoles(catalogue, now);
        ensureBootstrapAdmin(now);
    }

    private Map<Permission, AppPermission> ensurePermissionCatalogue(Instant now) {
        Map<Permission, AppPermission> result = new HashMap<>();
        int added = 0;
        for (Permission permission : catalog.permissions()) {
            AppPermission entity = permissions
                    .findByResourceAndFeatureAndAction(permission.resource(), permission.feature(), permission.action())
                    .orElse(null);
            if (entity == null) {
                entity = permissions.save(new AppPermission(permission, now));
                added++;
            }
            result.put(permission, entity);
        }
        if (added > 0) {
            log.info("Seed: added {} system-defined permission(s)", added);
        }
        return result;
    }

    private void ensureDefaultRoles(Map<Permission, AppPermission> catalogue, Instant now) {
        for (String roleName : catalog.roleNames()) {
            String markerKey = ROLE_MARKER_PREFIX + roleName;
            if (markers.existsById(markerKey)) {
                continue;
            }
            Role role = new Role(roleName, catalog.roleDescription(roleName));
            catalog.defaultGrants(roleName).forEach(p -> role.grant(catalogue.get(p)));
            Role saved = roles.save(role);
            markers.save(new SeedMarker(markerKey, saved.getId(), now));
            log.info("Seed: created default role '{}' with {} permission(s)", roleName, saved.getPermissions().size());
        }
    }

    private void ensureBootstrapAdmin(Instant now) {
        if (markers.existsById(BOOTSTRAP_ADMIN_MARKER)) {
            return;
        }
        AuthProperties.BootstrapAdmin admin = properties.getBootstrapAdmin();
        validateBootstrapCredentials(admin);
        if (users.existsByEmailNormalized(EmailAddresses.normalize(admin.getEmail()))) {
            throw new IllegalStateException("Bootstrap admin cannot be created: a staff user with BOOTSTRAP_ADMIN_EMAIL already exists");
        }
        Role administrator = markers.findById(ROLE_MARKER_PREFIX + DefaultSeedCatalog.ADMINISTRATOR)
                .map(SeedMarker::getRefId)
                .flatMap(roles::findById)
                .orElseThrow(() -> new IllegalStateException(
                        "Bootstrap admin cannot be created: the default Administrator role no longer exists"));

        StaffUser user = new StaffUser(admin.getFirstName(), admin.getLastName(), admin.getEmail());
        user.assignRole(administrator);
        user = users.save(user);
        accounts.save(LoginAccount.local(user.getId(), admin.getEmail(), passwordEncoder.encode(admin.getPassword())));
        markers.save(new SeedMarker(BOOTSTRAP_ADMIN_MARKER, user.getId(), now));
        log.info("Seed: created bootstrap Admin user id={} (Local login)", user.getId());
    }

    private static void validateBootstrapCredentials(AuthProperties.BootstrapAdmin admin) {
        String email = admin.getEmail() == null ? null : admin.getEmail().trim();
        if (email == null || email.isEmpty() || admin.getPassword() == null || admin.getPassword().isEmpty()) {
            throw new IllegalStateException("First initialisation requires the bootstrap Admin credentials: set "
                    + "BOOTSTRAP_ADMIN_EMAIL and BOOTSTRAP_ADMIN_PASSWORD (outingco.auth.bootstrap-admin.*). "
                    + "No default is used (A-211).");
        }
        if (!EmailAddresses.isWellFormed(email)) {
            throw new IllegalStateException("BOOTSTRAP_ADMIN_EMAIL is not a valid email address (max 254 characters)");
        }
        if (blankOrLonger(admin.getFirstName(), 50) || blankOrLonger(admin.getLastName(), 100)) {
            throw new IllegalStateException("BOOTSTRAP_ADMIN_FIRST_NAME (<=50) and BOOTSTRAP_ADMIN_LAST_NAME (<=100) must not be blank");
        }
    }

    private static boolean blankOrLonger(String value, int max) {
        return value == null || value.isBlank() || value.trim().length() > max;
    }
}
