package com.outingco.identity.it;

import static org.assertj.core.api.Assertions.assertThat;

import com.outingco.common.security.Permission;
import com.outingco.identity.service.admin.AdminDefinition;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Step 6 of AUTH_PLAN §8 (S6, S11). "Every service" is exercised through both paths a service can take:
 * the local check (identity-service itself, immediate) and the offline JWT + Kafka denylist check used by the 5 other
 * services (refused once the revocation event arrives, bounded by their max-staleness).
 */
class SessionRevocationIntegrationTest extends IdentityIntegrationTestBase {

    private static final String PASSWORD = "S3cret-pass";
    private static final Permission STAFF_VIEW = new Permission("User", "Staff users", "View");
    private static final Permission STAFF_EDIT = new Permission("User", "Staff users", "Edit");
    private static final Permission ACCOUNT_DELETE = new Permission("User", "Login accounts", "Delete");

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registerDatabase(registry, "it_revocation");
    }

    private String adminSession;
    private Long adminId;

    @BeforeEach
    void admin() throws Exception {
        String email = TestData.uniqueEmail("admin");
        List<Permission> adminPermissions = new ArrayList<>(AdminDefinition.MINIMUM_PERMISSIONS);
        adminPermissions.addAll(List.of(STAFF_VIEW, ACCOUNT_DELETE));
        adminId = data.user("Admin");
        data.assign(adminId, data.role("full-admin", adminPermissions));
        data.localAccount(adminId, email, PASSWORD);
        adminSession = token(email, PASSWORD);
    }

    private record Member(Long userId, String email, Long localAccountId) {
    }

    private Member member(String name) {
        Long user = data.user(name);
        String email = TestData.uniqueEmail(name.toLowerCase());
        return new Member(user, email, data.localAccount(user, email, PASSWORD));
    }

    private void assertUnauthenticatedEverywhere(String session) throws Exception {
        assertThat(probeAuthenticated(session)).isEqualTo(401);
        awaitRefusedByOtherService(session);
    }

    private void assertUsableEverywhere(String session) throws Exception {
        assertThat(probeAuthenticated(session)).isEqualTo(200);
        assertThat(introspectByOtherService(session)).isPresent();
    }

    @Test
    void acUm10_acAuth11_acAuth21_deactivateRevokesEverySessionAndBlocksBothAccounts() throws Exception {
        Member u = member("Deact");
        data.microsoftAccount(u.userId(), u.email(), "ext-deact-" + u.userId());
        String s1 = token(u.email(), PASSWORD);
        String s2 = token(u.email(), PASSWORD);
        assertThat(introspectByOtherService(s1)).isPresent();

        MvcResult result = deactivate(adminSession, u.userId());
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(body(result).get("active").asBoolean()).isFalse();

        // T = response received: every request started afterwards is refused
        assertUnauthenticatedEverywhere(s1);
        assertUnauthenticatedEverywhere(s2);
        assertThat(loginLocal(u.email(), PASSWORD).getResponse().getStatus()).isEqualTo(401);
        Integer revoked = jdbc.queryForObject("SELECT COUNT(*) FROM auth_session WHERE user_id = ? AND revoke_reason = 'USER_DEACTIVATED'",
                Integer.class, u.userId());
        assertThat(revoked).isEqualTo(2);
    }

    @Test
    void acAuth12_acUm11_reactivateDoesNotRestoreOldSessionsButAllowsNewLogin() throws Exception {
        Member u = member("React");
        String old = token(u.email(), PASSWORD);
        deactivate(adminSession, u.userId());

        MvcResult result = reactivate(adminSession, u.userId());
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(body(result).get("active").asBoolean()).isTrue();

        assertUnauthenticatedEverywhere(old);
        assertUsableEverywhere(token(u.email(), PASSWORD));
    }

    @Test
    void acAuth20_acUm51_acUm16_deletingL1RevokesOnlyL1Sessions() throws Exception {
        Member u = member("Accts");
        data.microsoftAccount(u.userId(), u.email(), "M1-" + u.userId());
        String l1a = token(u.email(), PASSWORD);
        String l1b = token(u.email(), PASSWORD);
        String m1 = body(secondAccountSession(u.userId())).get("accessToken").asText();

        MvcResult result = deleteAccount(adminSession, u.userId(), u.localAccountId());
        assertThat(result.getResponse().getStatus()).isEqualTo(204);

        assertUnauthenticatedEverywhere(l1a);
        assertUnauthenticatedEverywhere(l1b);
        assertUsableEverywhere(m1);
        assertThat(loginLocal(u.email(), PASSWORD).getResponse().getStatus()).isEqualTo(401);
    }

    /** Agreed fallback while Microsoft is not configured: BR-2 is checked with a second Local account (stands in for M1). */
    private MvcResult secondAccountSession(Long userId) throws Exception {
        String email = TestData.uniqueEmail("m1local");
        // BR-2 check with a second Local account when Microsoft is not available (agreed fallback)
        data.localAccount(userId, email, PASSWORD);
        return loginLocal(email, PASSWORD);
    }

    @Test
    void acUm33_adminDeletingAccountOfCurrentSessionLosesThatSessionOnly() throws Exception {
        String secondEmail = TestData.uniqueEmail("admin2nd");
        data.localAccount(adminId, secondEmail, PASSWORD);
        Long currentAccount = jdbc.queryForObject(
                "SELECT login_account_id FROM auth_session WHERE user_id = ? ORDER BY created_at DESC LIMIT 1", Long.class, adminId);

        assertThat(deleteAccount(adminSession, adminId, currentAccount).getResponse().getStatus()).isEqualTo(204);

        assertUnauthenticatedEverywhere(adminSession);
        assertUsableEverywhere(token(secondEmail, PASSWORD));
    }

    @Test
    void acUm05_acUm49_acAuth23_permissionDeniedWhenVisibleButActionNotGranted() throws Exception {
        Member caseManager = member("CaseMgr");
        data.assign(caseManager.userId(), data.role("cm", List.of(STAFF_VIEW, STAFF_EDIT)));
        String cmSession = token(caseManager.email(), PASSWORD);
        Member target = member("Target");

        MvcResult deact = deactivate(cmSession, target.userId());
        assertThat(deact.getResponse().getStatus()).isEqualTo(403);
        assertThat(body(deact).get("code").asText()).isEqualTo("PERMISSION_DENIED");

        jdbc.update("UPDATE staff_user SET active = FALSE WHERE id = ?", target.userId());
        assertThat(reactivate(cmSession, target.userId()).getResponse().getStatus()).isEqualTo(403);

        MvcResult delete = deleteAccount(cmSession, target.userId(), target.localAccountId());
        assertThat(delete.getResponse().getStatus()).isEqualTo(403);
        assertThat(jdbc.queryForObject("SELECT deleted FROM login_account WHERE id = ?", Boolean.class,
                target.localAccountId())).isFalse();
    }

    @Test
    void cannotViewStaffUsersMeansNotFound() throws Exception {
        Member driver = member("Driver");
        String session = token(driver.email(), PASSWORD);
        Member target = member("Hidden");
        MvcResult result = deactivate(session, target.userId());
        assertThat(result.getResponse().getStatus()).isEqualTo(404);
        assertThat(body(result).get("code").asText()).isEqualTo("NOT_FOUND");
    }

    @Test
    void acAuth24_deletedOrUnknownUserIsNotFound() throws Exception {
        Member deleted = member("Gone");
        jdbc.update("UPDATE staff_user SET deleted = TRUE WHERE id = ?", deleted.userId());

        assertThat(deactivate(adminSession, deleted.userId()).getResponse().getStatus()).isEqualTo(404);
        assertThat(reactivate(adminSession, deleted.userId()).getResponse().getStatus()).isEqualTo(404);
        assertThat(deactivate(adminSession, 999_999L).getResponse().getStatus()).isEqualTo(404);
        assertThat(reactivate(adminSession, 999_999L).getResponse().getStatus()).isEqualTo(404);
        // login account of a deleted user, or an account of another user / already deleted -> not found
        assertThat(deleteAccount(adminSession, deleted.userId(), deleted.localAccountId()).getResponse().getStatus()).isEqualTo(404);
        Member other = member("Other");
        assertThat(deleteAccount(adminSession, other.userId(), deleted.localAccountId()).getResponse().getStatus()).isEqualTo(404);
        deleteAccount(adminSession, other.userId(), other.localAccountId());
        assertThat(deleteAccount(adminSession, other.userId(), other.localAccountId()).getResponse().getStatus()).isEqualTo(404);
    }

    @Test
    void invalidStatusTransitionsAreRefusedWithReasonAndNotAudited() throws Exception {
        Member u = member("Trans");
        MvcResult reactivateActive = reactivate(adminSession, u.userId());
        assertThat(reactivateActive.getResponse().getStatus()).isEqualTo(409);
        assertThat(body(reactivateActive).get("message").asText()).isEqualTo("The user is already active");

        deactivate(adminSession, u.userId());
        MvcResult deactivateInactive = deactivate(adminSession, u.userId());
        assertThat(deactivateInactive.getResponse().getStatus()).isEqualTo(409);
        assertThat(body(deactivateInactive).get("message").asText()).isEqualTo("The user is already inactive");

        assertThat(auditCount("USER_DEACTIVATED", u.userId().toString())).isEqualTo(1);
        assertThat(auditCount("USER_REACTIVATED", u.userId().toString())).isZero();
    }

    @Test
    void acUm24_selfDeactivateIsBlocked() throws Exception {
        MvcResult result = deactivate(adminSession, adminId);
        assertThat(result.getResponse().getStatus()).isEqualTo(409);
        assertThat(body(result).get("message").asText()).contains("yourself");
        assertUsableEverywhere(adminSession);
    }

    @Test
    void acAuth25_operationsAreAuditedWithActorTimeAndTarget() throws Exception {
        Member u = member("Audited");
        deactivate(adminSession, u.userId());
        reactivate(adminSession, u.userId());
        deleteAccount(adminSession, u.userId(), u.localAccountId());

        for (String[] row : new String[][] {
                {"USER_DEACTIVATED", u.userId().toString()},
                {"USER_REACTIVATED", u.userId().toString()},
                {"LOGIN_ACCOUNT_DELETED", u.localAccountId().toString()}}) {
            var audit = jdbc.queryForMap("SELECT * FROM audit_log WHERE action = ? AND target_id = ?", row[0], row[1]);
            assertThat(audit.get("actor_user_id")).isEqualTo(adminId.toString());
            assertThat(audit.get("occurred_at")).isNotNull();
        }
        assertThat(jdbc.queryForObject("SELECT updated_by FROM staff_user WHERE id = ?", String.class, u.userId()))
                .isEqualTo(adminId.toString());
    }
}
