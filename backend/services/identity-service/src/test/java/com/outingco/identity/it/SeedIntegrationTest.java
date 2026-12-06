package com.outingco.identity.it;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.outingco.identity.config.AuthProperties;
import com.outingco.identity.repository.AppPermissionRepository;
import com.outingco.identity.repository.LockoutGuardRepository;
import com.outingco.identity.repository.LoginAccountRepository;
import com.outingco.identity.repository.RoleRepository;
import com.outingco.identity.repository.SeedMarkerRepository;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.admin.AdminDefinition;
import com.outingco.identity.service.seed.DefaultDataSeeder;
import com.outingco.identity.service.seed.DefaultSeedCatalog;
import java.time.Clock;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** AUTH-23..26 / A-211. Initial state is checked first, before the re-run test changes it. */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SeedIntegrationTest extends IdentityIntegrationTestBase {

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registerDatabase(registry, "it_seed");
    }

    @Autowired private DefaultDataSeeder seeder;
    @Autowired private StaffUserRepository users;
    @Autowired private AppPermissionRepository permissions;
    @Autowired private RoleRepository roles;
    @Autowired private LoginAccountRepository accounts;
    @Autowired private SeedMarkerRepository markers;
    @Autowired private LockoutGuardRepository guard;
    @Autowired private PasswordEncoder encoder;
    @Autowired private PlatformTransactionManager txManager;

    @Test
    @Order(1)
    void acAuth16_initialSeedHasCatalogueRolesAndUsableBootstrapAdmin() throws Exception {
        assertThat(permissions.count()).isEqualTo(DefaultSeedCatalog.INSTANCE.permissions().size());
        assertThat(jdbc.queryForList("SELECT name FROM app_role WHERE deleted = FALSE", String.class))
                .containsAll(DefaultSeedCatalog.INSTANCE.roleNames());
        Long bootstrapId = jdbc.queryForObject("SELECT ref_id FROM seed_marker WHERE item_key = 'bootstrap-admin'", Long.class);
        assertThat(users.findAdminUserIds(AdminDefinition.MINIMUM_AUTHORITIES, AdminDefinition.MINIMUM_AUTHORITIES.size()))
                .contains(bootstrapId);
        assertThat(jdbc.queryForObject("SELECT login_method FROM login_account WHERE user_id = ?", String.class, bootstrapId))
                .isEqualTo("LOCAL");
        String hash = jdbc.queryForObject("SELECT password_hash FROM login_account WHERE user_id = ?", String.class, bootstrapId);
        assertThat(hash).startsWith("$2").doesNotContain(BOOTSTRAP_PASSWORD);
        assertThat(token(BOOTSTRAP_EMAIL, BOOTSTRAP_PASSWORD)).isNotBlank();
        Integer coordinatorGrants = jdbc.queryForObject("SELECT COUNT(*) FROM role_permission rp JOIN app_role r ON r.id = rp.role_id"
                + " WHERE r.name = 'Outing coordinator'", Integer.class);
        assertThat(coordinatorGrants).isEqualTo(DefaultSeedCatalog.INSTANCE.defaultGrants("Outing coordinator").size());
    }

    @Test
    @Order(2)
    void acAuth17_reRunDoesNotRecreateOrResetAnything() {
        Long bootstrapId = jdbc.queryForObject("SELECT ref_id FROM seed_marker WHERE item_key = 'bootstrap-admin'", Long.class);
        Long coordinator = roleId("Outing coordinator");
        Long driver = roleId("Driver");
        Long approver = roleId("Approver");
        Long removedPermission = jdbc.queryForObject("SELECT MIN(permission_id) FROM role_permission WHERE role_id = ?", Long.class, coordinator);
        Long addedPermission = jdbc.queryForObject("SELECT id FROM app_permission WHERE resource='Price' AND action='Delete'", Long.class);
        jdbc.update("DELETE FROM role_permission WHERE role_id = ? AND permission_id = ?", coordinator, removedPermission);
        jdbc.update("INSERT INTO role_permission (role_id, permission_id) VALUES (?, ?)", coordinator, addedPermission);
        jdbc.update("UPDATE app_role SET name = 'Chauffeur', name_normalized = 'chauffeur' WHERE id = ?", driver);
        jdbc.update("UPDATE app_role SET deleted = TRUE WHERE id = ?", approver);
        jdbc.update("UPDATE staff_user SET active = FALSE WHERE id = ?", bootstrapId);
        String hashBefore = jdbc.queryForObject("SELECT password_hash FROM login_account WHERE user_id = ?", String.class, bootstrapId);
        long permissionsBefore = permissions.count();
        long rolesBefore = jdbc.queryForObject("SELECT COUNT(*) FROM app_role", Long.class);
        long usersBefore = jdbc.queryForObject("SELECT COUNT(*) FROM staff_user", Long.class);
        try {
            seeder.seed();

            assertThat(permissions.count()).isEqualTo(permissionsBefore);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM app_role", Long.class)).isEqualTo(rolesBefore);
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM app_role WHERE name IN ('Driver','Approver') AND deleted = FALSE",
                    Integer.class)).isZero();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM role_permission WHERE role_id = ? AND permission_id = ?",
                    Integer.class, coordinator, removedPermission)).isZero();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM role_permission WHERE role_id = ? AND permission_id = ?",
                    Integer.class, coordinator, addedPermission)).isOne();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM staff_user", Long.class)).isEqualTo(usersBefore);
            assertThat(jdbc.queryForObject("SELECT active FROM staff_user WHERE id = ?", Boolean.class, bootstrapId)).isFalse();
            assertThat(jdbc.queryForObject("SELECT password_hash FROM login_account WHERE user_id = ?", String.class, bootstrapId))
                    .isEqualTo(hashBefore);
        } finally {
            jdbc.update("UPDATE staff_user SET active = TRUE WHERE id = ?", bootstrapId);
        }
    }

    @Test
    @Order(3)
    void auth24_firstInitialisationWithoutCredentialsFailsClearly() {
        AuthProperties noCredentials = new AuthProperties();
        DefaultDataSeeder fresh = new DefaultDataSeeder(permissions, roles, users, accounts, markers, guard, encoder,
                noCredentials, Clock.systemUTC());
        TransactionTemplate tx = new TransactionTemplate(txManager);

        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            status.setRollbackOnly();
            jdbc.update("DELETE FROM seed_marker WHERE item_key = 'bootstrap-admin'");
            fresh.seed();
        })).isInstanceOf(IllegalStateException.class).hasMessageContaining("BOOTSTRAP_ADMIN_EMAIL");

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM seed_marker WHERE item_key = 'bootstrap-admin'", Integer.class)).isOne();
    }

    private Long roleId(String name) {
        return jdbc.queryForObject("SELECT id FROM app_role WHERE name = ?", Long.class, name);
    }
}
