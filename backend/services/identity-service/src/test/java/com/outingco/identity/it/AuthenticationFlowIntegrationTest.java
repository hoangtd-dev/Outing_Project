package com.outingco.identity.it;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.fasterxml.jackson.databind.JsonNode;
import com.outingco.common.security.Permission;
import com.outingco.identity.service.microsoft.MicrosoftIdTokenVerifier;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MvcResult;

/** Steps 2-5 and 7 of AUTH_PLAN §8: login, generic failures, audit, sessions, logout, me, probes, Microsoft. */
@ExtendWith(OutputCaptureExtension.class)
class AuthenticationFlowIntegrationTest extends IdentityIntegrationTestBase {

    private static final String PASSWORD = "Corr3ct horse ";
    private static final Permission BOOKINGS_VIEW = new Permission("Booking", "Bookings", "View");
    private static final Permission BOOKINGS_CANCEL = new Permission("Booking", "Bookings", "Cancel");
    private static final Permission STAFF_VIEW = new Permission("User", "Staff users", "View");

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registerDatabase(registry, "it_auth_flow");
    }

    /** Simulated Microsoft (tenant config pending Q82/Q84): token "ms:<externalId>" verifies to that External ID. */
    @MockBean
    private MicrosoftIdTokenVerifier microsoftVerifier;
    @Autowired
    private com.outingco.identity.service.access.UserAccessVersionService accessVersions;
    @Autowired
    private org.springframework.transaction.PlatformTransactionManager txManager;
    private org.springframework.transaction.support.TransactionTemplate txTemplate;

    @BeforeEach
    void simulateMicrosoft() {
        txTemplate = new org.springframework.transaction.support.TransactionTemplate(txManager);
        when(microsoftVerifier.verifyAndGetExternalId(anyString())).thenAnswer(inv -> {
            String token = inv.getArgument(0);
            return token.startsWith("ms:") ? Optional.of(token.substring(3)) : Optional.empty();
        });
    }

    // ---- Login Local ----------------------------------------------------------------------------------------

    @Test
    void acUm07_acAuth01_localLoginTrimsAndIgnoresEmailCase() throws Exception {
        Long user = data.user("An");
        String email = TestData.uniqueEmail("an");
        data.localAccount(user, email, PASSWORD);

        MvcResult result = loginLocal("  " + email.toUpperCase() + " ", PASSWORD);

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        JsonNode body = body(result);
        assertThat(body.get("tokenType").asText()).isEqualTo("Bearer");
        assertThat(body.get("accessToken").asText()).hasSizeGreaterThan(40);
    }

    @Test
    void passwordIsNotTrimmed_A208() throws Exception {
        Long user = data.user("Pw");
        String email = TestData.uniqueEmail("pw");
        data.localAccount(user, email, PASSWORD);
        assertThat(loginLocal(email, PASSWORD.trim()).getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void acAuth03_acUm08_acUm40_acUm41_everyFailureLooksTheSame() throws Exception {
        String ok = TestData.uniqueEmail("ok");
        data.localAccount(data.user("Ok"), ok, PASSWORD);

        Long inactive = data.user("Inactive");
        String inactiveEmail = TestData.uniqueEmail("inactive");
        data.localAccount(inactive, inactiveEmail, PASSWORD);
        jdbc.update("UPDATE staff_user SET active = FALSE WHERE id = ?", inactive);

        Long deletedUser = data.user("Deleted");
        String deletedUserEmail = TestData.uniqueEmail("deleteduser");
        data.localAccount(deletedUser, deletedUserEmail, PASSWORD);
        jdbc.update("UPDATE staff_user SET deleted = TRUE WHERE id = ?", deletedUser);

        Long withDeletedAccount = data.user("DelAcc");
        String deletedAccountEmail = TestData.uniqueEmail("deletedacc");
        Long account = data.localAccount(withDeletedAccount, deletedAccountEmail, PASSWORD);
        jdbc.update("UPDATE login_account SET deleted = TRUE WHERE id = ?", account);

        List<MvcResult> failures = List.of(
                loginLocal(TestData.uniqueEmail("nobody"), PASSWORD),
                loginLocal(ok, "wrong"),
                loginLocal(deletedAccountEmail, PASSWORD),
                loginLocal(inactiveEmail, PASSWORD),
                loginLocal(deletedUserEmail, PASSWORD),
                loginRaw("{\"loginEmail\":\"\",\"password\":\"x\"}"),
                loginRaw("{\"loginEmail\":\"" + ok + "\"}"),
                loginMicrosoft("ms:UNKNOWN-EXTERNAL-ID"));

        for (MvcResult failure : failures) {
            assertThat(failure.getResponse().getStatus()).isEqualTo(401);
            JsonNode body = body(failure);
            assertThat(body.get("code").asText()).isEqualTo("LOGIN_FAILED");
            assertThat(body.get("message").asText()).isEqualTo("Login failed. Check your login details and try again.");
            assertThat(body.get("fieldErrors")).isEmpty();
        }
    }

    @Test
    void acAuth04_microsoftOnlyAccountCannotLogInLocally() throws Exception {
        Long user = data.user("MsOnly");
        String email = TestData.uniqueEmail("msonly");
        data.microsoftAccount(user, email, "ext-" + email);
        assertThat(loginLocal(email, "anything").getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void acAuth19_acAuth18_auditOfLoginsWithoutPasswords(CapturedOutput output) throws Exception {
        Long user = data.user("Audit");
        String email = TestData.uniqueEmail("audit");
        Long accountId = data.localAccount(user, email, PASSWORD);
        String typedPassword = "Typed-Secret-" + System.nanoTime();

        token(email, PASSWORD);
        loginLocal("  " + email + "  ", typedPassword);
        loginLocal(typedPassword, typedPassword);

        Map<String, Object> success = jdbc.queryForMap(
                "SELECT * FROM audit_log WHERE action='LOGIN' AND outcome='SUCCESS' AND user_id=?", user);
        assertThat(success.get("login_account_id")).isEqualTo(accountId);
        assertThat(success.get("login_method")).isEqualTo("LOCAL");
        assertThat(success.get("occurred_at")).isNotNull();

        Map<String, Object> wrongPassword = jdbc.queryForMap(
                "SELECT * FROM audit_log WHERE action='LOGIN' AND outcome='FAILURE' AND login_email=?", email);
        assertThat(wrongPassword.get("reason")).isEqualTo("WRONG_PASSWORD");
        assertThat(wrongPassword.get("login_method")).isEqualTo("LOCAL");

        Integer notAnEmail = jdbc.queryForObject("SELECT COUNT(*) FROM audit_log WHERE action='LOGIN' AND outcome='FAILURE'"
                + " AND reason='UNKNOWN_LOGIN' AND login_email IS NULL", Integer.class);
        assertThat(notAnEmail).isPositive();

        Integer leaked = jdbc.queryForObject("SELECT COUNT(*) FROM audit_log WHERE CONCAT_WS('|', login_email, reason,"
                + " target_id, actor_user_id) LIKE ?", Integer.class, "%" + typedPassword + "%");
        assertThat(leaked).isZero();
        assertThat(output.getAll()).doesNotContain(typedPassword).doesNotContain(PASSWORD.trim());
    }

    @Test
    void acAuth22_failureBranchesTakeSimilarTime() throws Exception {
        String wrongPwEmail = TestData.uniqueEmail("timing");
        data.localAccount(data.user("Timing"), wrongPwEmail, PASSWORD);
        Long inactive = data.user("TimingInactive");
        String inactiveEmail = TestData.uniqueEmail("timinginactive");
        data.localAccount(inactive, inactiveEmail, PASSWORD);
        jdbc.update("UPDATE staff_user SET active = FALSE WHERE id = ?", inactive);
        String deletedEmail = TestData.uniqueEmail("timingdeleted");
        Long deleted = data.localAccount(data.user("TimingDel"), deletedEmail, PASSWORD);
        jdbc.update("UPDATE login_account SET deleted = TRUE WHERE id = ?", deleted);

        loginLocal(wrongPwEmail, "warm-up");
        List<Long> medians = new ArrayList<>();
        medians.add(medianMillis(TestData.uniqueEmail("unknown"), PASSWORD));
        medians.add(medianMillis(wrongPwEmail, "wrong"));
        medians.add(medianMillis(inactiveEmail, PASSWORD));
        medians.add(medianMillis(deletedEmail, PASSWORD));

        assertThat(Collections.max(medians) - Collections.min(medians)).as("medians %s", medians).isLessThanOrEqualTo(50);
    }

    private long medianMillis(String email, String password) throws Exception {
        List<Long> samples = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            long start = System.nanoTime();
            assertThat(loginLocal(email, password).getResponse().getStatus()).isEqualTo(401);
            samples.add((System.nanoTime() - start) / 1_000_000);
        }
        Collections.sort(samples);
        return samples.get(samples.size() / 2);
    }

    // ---- Sessions & logout ------------------------------------------------------------------------------------

    @Test
    void acAuth07_logoutEndsOnlyThatSession() throws Exception {
        String email = TestData.uniqueEmail("logout");
        data.localAccount(data.user("Logout"), email, PASSWORD);
        String p1 = token(email, PASSWORD);
        String p2 = token(email, PASSWORD);

        assertThat(logout(p1)).isEqualTo(204);

        assertThat(probeAuthenticated(p1)).isEqualTo(401);
        awaitRefusedByOtherService(p1);
        assertThat(probeAuthenticated(p2)).isEqualTo(200);
        assertThat(introspectByOtherService(p2)).isPresent();
    }

    @Test
    void acAuth08_logoutOfEndedSessionSucceedsWithoutAudit() throws Exception {
        String email = TestData.uniqueEmail("relogout");
        Long user = data.user("Relogout");
        data.localAccount(user, email, PASSWORD);
        String loggedOut = token(email, PASSWORD);
        logout(loggedOut);
        String expired = token(email, PASSWORD);
        clock.advance(Duration.ofMinutes(3));
        Integer before = jdbc.queryForObject("SELECT COUNT(*) FROM audit_log WHERE action='LOGOUT' AND user_id=?", Integer.class, user);

        assertThat(logout(loggedOut)).isEqualTo(204);
        assertThat(logout(expired)).isEqualTo(204);
        assertThat(logout("never-issued")).isEqualTo(204);
        assertThat(logout(null)).isEqualTo(204);

        Integer after = jdbc.queryForObject("SELECT COUNT(*) FROM audit_log WHERE action='LOGOUT' AND user_id=?", Integer.class, user);
        assertThat(after).isEqualTo(before).isEqualTo(1);
        assertThat(probeAuthenticated(loggedOut)).isEqualTo(401);
    }

    @Test
    void acAuth14_sessionExpiresAbsolutelyEvenWhenUsedContinuously() throws Exception {
        String email = TestData.uniqueEmail("expiry");
        data.localAccount(data.user("Expiry"), email, PASSWORD);
        String session = token(email, PASSWORD);

        for (int i = 0; i < 3; i++) {
            clock.advance(Duration.ofSeconds(35));
            assertThat(probeAuthenticated(session)).isEqualTo(200);
        }
        clock.advance(Duration.ofSeconds(30)); // 2m05s after login, test profile duration = PT2M

        assertThat(probeAuthenticated(session)).isEqualTo(401);
        assertThat(introspectByOtherService(session)).isEmpty(); // access token exp = session absolute expiry
    }

    @Test
    void acAuth13_missingOrForgedCredentialsAreUnauthenticatedButPublicPathsWork() throws Exception {
        assertThat(probeAuthenticated(null)).isEqualTo(401);
        assertThat(probeAuthenticated("forged-token")).isEqualTo(401);
        MvcResult me = me("forged-token");
        assertThat(me.getResponse().getStatus()).isEqualTo(401);
        assertThat(body(me).get("code").asText()).isEqualTo("UNAUTHENTICATED");
        assertThat(send(get("/api/identity/ping"), "forged-token").getResponse().getStatus()).isEqualTo(200);
        assertThat(send(get("/actuator/health"), null).getResponse().getStatus()).isEqualTo(200);
        assertThat(logout("forged-token")).isEqualTo(204);
        assertThat(token(BOOTSTRAP_EMAIL, BOOTSTRAP_PASSWORD)).isNotBlank();
    }

    @Test
    void jwksIsPublicAndContainsNoPrivateKeyMaterial() throws Exception {
        MvcResult result = send(get("/.well-known/jwks.json"), null);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        JsonNode key = body(result).get("keys").get(0);
        assertThat(key.get("kty").asText()).isEqualTo("RSA");
        assertThat(key.get("alg").asText()).isEqualTo("RS256");
        assertThat(key.has("d")).isFalse();
        assertThat(key.has("p")).isFalse();
        // the former introspection endpoint is gone
        assertThat(mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .post("/internal/identity/sessions/introspect").contentType("application/json")
                .content("{\"token\":\"x\"}")).andReturn().getResponse().getStatus()).isEqualTo(401);
    }

    // ---- Me / effective permissions ----------------------------------------------------------------------------

    @Test
    void acAuth02_userWithoutRoleLogsInWithEmptyPermissions() throws Exception {
        String email = TestData.uniqueEmail("norole");
        data.localAccount(data.user("NoRole"), email, PASSWORD);
        String session = token(email, PASSWORD);

        MvcResult me = me(session);
        assertThat(me.getResponse().getStatus()).isEqualTo(200);
        assertThat(body(me).get("effectivePermissions")).isEmpty();
        assertThat(body(me).get("roles")).isEmpty();
        assertThat(probePermission(session)).isEqualTo(403);
        assertThat(introspectByOtherService(session).orElseThrow().permissions()).isEmpty();
    }

    @Test
    void acAuth09_acUm42_meShowsProfileRolesAccountsAndDistinctPermissions() throws Exception {
        Long user = data.user("Me");
        jdbc.update("UPDATE staff_user SET date_of_birth = '1990-05-17', phone = '0400111222' WHERE id = ?", user);
        data.assign(user, data.role("A", List.of(BOOKINGS_VIEW)));
        data.assign(user, data.role("B", List.of(BOOKINGS_VIEW, BOOKINGS_CANCEL)));
        String email = TestData.uniqueEmail("me");
        Long local = data.localAccount(user, email, PASSWORD);
        data.microsoftAccount(user, email, "ext-me-" + user);
        String session = token(email, PASSWORD);

        MvcResult result = me(session);
        String raw = result.getResponse().getContentAsString();
        JsonNode me = body(result);

        assertThat(me.get("userId").asLong()).isEqualTo(user);
        assertThat(me.get("firstName").asText()).isEqualTo("Me");
        assertThat(me.get("email").asText()).isNotBlank();
        assertThat(me.get("dateOfBirth").asText()).isEqualTo("1990-05-17");
        assertThat(me.get("phone").asText()).isEqualTo("0400111222");
        assertThat(me.get("roles")).hasSize(2);
        assertThat(me.get("loginAccounts")).hasSize(2);
        assertThat(me.get("loginAccounts").get(0).get("loginMethod").asText()).isEqualTo("LOCAL");
        assertThat(me.get("loginAccounts").get(1).get("loginMethod").asText()).isEqualTo("MICROSOFT");
        assertThat(me.get("currentLoginAccountId").asLong()).isEqualTo(local);
        Set<String> permissions = new TreeSet<>();
        me.get("effectivePermissions").forEach(p -> permissions.add(
                p.get("resource").asText() + "/" + p.get("feature").asText() + "/" + p.get("action").asText()));
        assertThat(me.get("effectivePermissions")).hasSize(2);
        assertThat(permissions).containsExactly("Booking/Bookings/Cancel", "Booking/Bookings/View");
        assertThat(raw).doesNotContainIgnoringCase("password").doesNotContain(PASSWORD.trim());
    }

    @Test
    void acAuth10_acUm22_permissionChangesApplyOnNextRequest() throws Exception {
        Long user = data.user("Perm");
        Long roleB = data.role("B", List.of(STAFF_VIEW));
        data.assign(user, roleB);
        String email = TestData.uniqueEmail("perm");
        data.localAccount(user, email, PASSWORD);
        String session = token(email, PASSWORD);
        assertThat(probePermission(session)).isEqualTo(200);

        String refreshToken = body(loginLocal(email, PASSWORD)).get("refreshToken").asText();
        assertThat(introspectByOtherService(session).orElseThrow().permissions()).containsExactly("User/Staff users/View");

        // role removed (as the CRUD slice will do: data change + access version raised in the same transaction)
        txTemplate.executeWithoutResult(s -> {
            jdbc.update("DELETE FROM user_role WHERE user_id = ? AND role_id = ?", user, roleB);
            accessVersions.permissionsChanged(List.of(user));
        });
        // identity-service: live from the database on the very next request
        assertThat(probePermission(session)).isEqualTo(403);
        assertThat(body(me(session)).get("effectivePermissions")).isEmpty();
        // other services: the token carrying the old permissions is refused once the event arrived ...
        awaitRefusedByOtherService(session);
        // ... and the refreshed token carries the current (empty) permissions
        String refreshed = body(refresh(refreshToken)).get("accessToken").asText();
        assertThat(introspectByOtherService(refreshed).orElseThrow().permissions()).isEmpty();

        data.assign(user, roleB);
        assertThat(probePermission(session)).isEqualTo(200);
        jdbc.update("UPDATE app_role SET deleted = TRUE WHERE id = ?", roleB);
        assertThat(probePermission(session)).isEqualTo(403);
        jdbc.update("UPDATE app_role SET deleted = FALSE WHERE id = ?", roleB);
        assertThat(probePermission(session)).isEqualTo(200);
        jdbc.update("DELETE FROM role_permission WHERE role_id = ?", roleB);
        assertThat(probePermission(session)).isEqualTo(403);
    }

    // ---- Microsoft (simulated) ---------------------------------------------------------------------------------

    @Test
    void acUm36_microsoftLoginMatchesExternalId() throws Exception {
        Long user = data.user("Ms");
        data.microsoftAccount(user, TestData.uniqueEmail("ms"), "X1-" + user);
        MvcResult result = loginMicrosoft("ms:X1-" + user);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        String session = body(result).get("accessToken").asText();
        assertThat(body(me(session)).get("userId").asLong()).isEqualTo(user);
    }

    @Test
    void acAuth05_acUm09_matchIsByExternalIdNotEmailAndNothingIsCreated() throws Exception {
        Long user = data.user("MsEmail");
        String email = TestData.uniqueEmail("msemail");
        data.microsoftAccount(user, email, "X1-" + user);
        Integer usersBefore = jdbc.queryForObject("SELECT COUNT(*) FROM staff_user", Integer.class);

        assertThat(loginMicrosoft("ms:X2-" + user).getResponse().getStatus()).isEqualTo(401);
        assertThat(loginMicrosoft("ms:" + email).getResponse().getStatus()).isEqualTo(401);
        assertThat(loginMicrosoft("rejected-by-microsoft").getResponse().getStatus()).isEqualTo(401);

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM staff_user", Integer.class)).isEqualTo(usersBefore);
    }

    @Test
    void acAuth06_deletedMicrosoftAccountCannotLogIn() throws Exception {
        Long user = data.user("MsDel");
        Long account = data.microsoftAccount(user, TestData.uniqueEmail("msdel"), "X1-del-" + user);
        jdbc.update("UPDATE login_account SET deleted = TRUE WHERE id = ?", account);
        assertThat(loginMicrosoft("ms:X1-del-" + user).getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void acUm40_inactiveUserFailsWithBothAccounts() throws Exception {
        Long user = data.user("MsInactive");
        String email = TestData.uniqueEmail("msinactive");
        data.localAccount(user, email, PASSWORD);
        data.microsoftAccount(user, email, "X-in-" + user);
        jdbc.update("UPDATE staff_user SET active = FALSE WHERE id = ?", user);

        MvcResult local = loginLocal(email, PASSWORD);
        MvcResult microsoft = loginMicrosoft("ms:X-in-" + user);
        assertThat(local.getResponse().getStatus()).isEqualTo(401);
        assertThat(microsoft.getResponse().getStatus()).isEqualTo(401);
        assertThat(body(microsoft).get("code")).isEqualTo(body(local).get("code"));
        assertThat(body(microsoft).get("message")).isEqualTo(body(local).get("message"));
    }
}
