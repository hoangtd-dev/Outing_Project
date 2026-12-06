package com.outingco.identity.it;

import static org.assertj.core.api.Assertions.assertThat;

import com.outingco.common.security.Permission;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.admin.AdminDefinition;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CyclicBarrier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MvcResult;

/** XF-02.6 / BR-3 / BR-3.1 / BR-4 in a database where the bootstrap Admin starts as the only Admin. */
class AdminLockoutIntegrationTest extends IdentityIntegrationTestBase {

    private static final String PASSWORD = "L0ckout-pass";
    private static final Permission STAFF_VIEW = new Permission("User", "Staff users", "View");
    private static final Permission STAFF_DEACTIVATE = new Permission("User", "Staff users", "Deactivate");
    private static final Permission ACCOUNT_DELETE = new Permission("User", "Login accounts", "Delete");

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registerDatabase(registry, "it_lockout");
    }

    @Autowired
    private StaffUserRepository users;
    private Long bootstrapId;
    private final HttpClient http = HttpClient.newHttpClient();

    @BeforeEach
    void onlyBootstrapAdminRemains() {
        bootstrapId = jdbc.queryForObject("SELECT ref_id FROM seed_marker WHERE item_key = 'bootstrap-admin'", Long.class);
        jdbc.update("DELETE FROM auth_session");
        jdbc.update("DELETE FROM user_access_version WHERE user_id <> ?", bootstrapId);
        jdbc.update("DELETE FROM user_role WHERE user_id <> ?", bootstrapId);
        jdbc.update("DELETE FROM login_account WHERE user_id <> ?", bootstrapId);
        jdbc.update("DELETE FROM staff_user WHERE id <> ?", bootstrapId);
        jdbc.update("UPDATE login_account SET deleted = FALSE, deleted_at = NULL WHERE user_id = ?", bootstrapId);
        jdbc.update("UPDATE staff_user SET active = TRUE WHERE id = ?", bootstrapId);
        jdbc.update("DELETE FROM role_permission WHERE role_id NOT IN (SELECT ref_id FROM seed_marker WHERE item_key LIKE 'role:%')");
        jdbc.update("DELETE FROM app_role WHERE id NOT IN (SELECT ref_id FROM seed_marker WHERE item_key LIKE 'role:%')");
        assertThat(admins()).containsExactly(bootstrapId);
    }

    private List<Long> admins() {
        return users.findAdminUserIds(AdminDefinition.MINIMUM_AUTHORITIES, AdminDefinition.MINIMUM_AUTHORITIES.size());
    }

    private Long bootstrapAccountId() {
        return jdbc.queryForObject("SELECT id FROM login_account WHERE user_id = ?", Long.class, bootstrapId);
    }

    private String operator(String name, List<Permission> permissions, String email) throws Exception {
        Long user = data.user(name);
        data.assign(user, data.role(name, permissions));
        data.localAccount(user, email, PASSWORD);
        return token(email, PASSWORD);
    }

    @Test
    void acUm23_lastAdminCannotBeDeactivatedByOthersOrSelf() throws Exception {
        String operator = operator("Op", List.of(STAFF_VIEW, STAFF_DEACTIVATE), TestData.uniqueEmail("op"));
        MvcResult byOther = deactivate(operator, bootstrapId);
        assertThat(byOther.getResponse().getStatus()).isEqualTo(409);
        assertThat(body(byOther).get("message").asText()).contains("without any Admin");

        String bootstrap = token(BOOTSTRAP_EMAIL, BOOTSTRAP_PASSWORD);
        assertThat(deactivate(bootstrap, bootstrapId).getResponse().getStatus()).isEqualTo(409);
        assertThat(admins()).containsExactly(bootstrapId);
    }

    @Test
    void acUm32_userWithAdminPermissionsButNoLoginAccountIsNotCounted() throws Exception {
        Long b = data.user("NoAccount");
        data.assign(b, data.role("admin-like", AdminDefinition.MINIMUM_PERMISSIONS));
        String operator = operator("Op", List.of(STAFF_VIEW, STAFF_DEACTIVATE), TestData.uniqueEmail("op"));

        assertThat(deactivate(operator, bootstrapId).getResponse().getStatus()).isEqualTo(409);
    }

    @Test
    void acUm31_lastAccountOfOnlyAdminCannotBeDeleted() throws Exception {
        String operator = operator("Op", List.of(STAFF_VIEW, ACCOUNT_DELETE), TestData.uniqueEmail("op"));
        assertThat(deleteAccount(operator, bootstrapId, bootstrapAccountId()).getResponse().getStatus()).isEqualTo(409);

        String bootstrap = token(BOOTSTRAP_EMAIL, BOOTSTRAP_PASSWORD);
        MvcResult self = deleteAccount(bootstrap, bootstrapId, bootstrapAccountId());
        assertThat(self.getResponse().getStatus()).isEqualTo(409);
        assertThat(jdbc.queryForObject("SELECT deleted FROM login_account WHERE id = ?", Boolean.class, bootstrapAccountId())).isFalse();
    }

    @Test
    void adminCanBeDeactivatedWhenAnotherAdminExists() throws Exception {
        Long second = data.admin("Second", TestData.uniqueEmail("second"), PASSWORD);
        String bootstrap = token(BOOTSTRAP_EMAIL, BOOTSTRAP_PASSWORD);
        assertThat(deactivate(bootstrap, second).getResponse().getStatus()).isEqualTo(200);
        assertThat(admins()).containsExactly(bootstrapId);
    }

    @RepeatedTest(3)
    void acUm26_concurrentMutualDeactivationLeavesAtLeastOneAdmin() throws Exception {
        String secondEmail = TestData.uniqueEmail("rival");
        List<Permission> permissions = new ArrayList<>(AdminDefinition.MINIMUM_PERMISSIONS);
        permissions.add(STAFF_VIEW);
        String rival = operator("Rival", permissions, secondEmail);
        Long rivalId = jdbc.queryForObject("SELECT user_id FROM login_account WHERE login_email = ?", Long.class, secondEmail);
        String bootstrap = token(BOOTSTRAP_EMAIL, BOOTSTRAP_PASSWORD);
        assertThat(admins()).containsExactlyInAnyOrder(bootstrapId, rivalId);

        List<Integer> statuses = concurrently(
                request(bootstrap, "POST", "/api/identity/users/" + rivalId + "/deactivate"),
                request(rival, "POST", "/api/identity/users/" + bootstrapId + "/deactivate"));

        assertThat(statuses.stream().filter(s -> s == 200).count()).as("statuses %s", statuses).isEqualTo(1);
        assertThat(admins()).hasSize(1);
    }

    @RepeatedTest(3)
    void acUm34_concurrentMutualAccountDeletionLeavesAtLeastOneAdmin() throws Exception {
        String rivalEmail = TestData.uniqueEmail("rival");
        List<Permission> permissions = new ArrayList<>(AdminDefinition.MINIMUM_PERMISSIONS);
        permissions.addAll(List.of(STAFF_VIEW, ACCOUNT_DELETE));
        String rival = operator("Rival", permissions, rivalEmail);
        Long rivalId = jdbc.queryForObject("SELECT user_id FROM login_account WHERE login_email = ?", Long.class, rivalEmail);
        Long rivalAccount = jdbc.queryForObject("SELECT id FROM login_account WHERE login_email = ?", Long.class, rivalEmail);
        String bootstrap = token(BOOTSTRAP_EMAIL, BOOTSTRAP_PASSWORD);

        List<Integer> statuses = concurrently(
                request(bootstrap, "DELETE", "/api/identity/users/" + rivalId + "/login-accounts/" + rivalAccount),
                request(rival, "DELETE", "/api/identity/users/" + bootstrapId + "/login-accounts/" + bootstrapAccountId()));

        assertThat(statuses.stream().filter(s -> s == 204).count()).as("statuses %s", statuses).isEqualTo(1);
        assertThat(admins()).hasSize(1);
    }

    private HttpRequest request(String token, String method, String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Authorization", "Bearer " + token)
                .method(method, HttpRequest.BodyPublishers.noBody())
                .build();
    }

    private List<Integer> concurrently(HttpRequest first, HttpRequest second) {
        CyclicBarrier barrier = new CyclicBarrier(2);
        CompletableFuture<Integer> a = CompletableFuture.supplyAsync(() -> sendAfter(barrier, first));
        CompletableFuture<Integer> b = CompletableFuture.supplyAsync(() -> sendAfter(barrier, second));
        return List.of(a.join(), b.join());
    }

    private int sendAfter(CyclicBarrier barrier, HttpRequest request) {
        try {
            barrier.await();
            return http.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    @Test
    void sanityBootstrapIsAdmin() {
        assertThat(admins()).contains(bootstrapId);
    }
}
