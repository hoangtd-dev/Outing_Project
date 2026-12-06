package com.outingco.identity.it;

import com.outingco.common.security.Permission;
import com.outingco.identity.entity.AppPermission;
import com.outingco.identity.entity.LoginAccount;
import com.outingco.identity.entity.Role;
import com.outingco.identity.entity.StaffUser;
import com.outingco.identity.repository.AppPermissionRepository;
import com.outingco.identity.repository.LoginAccountRepository;
import com.outingco.identity.repository.RoleRepository;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.admin.AdminDefinition;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

/** Test-only data (A-214): never part of the production seed. Every name/email is unique per call. */
public class TestData {

    private static final AtomicInteger SEQ = new AtomicInteger();

    private final StaffUserRepository users;
    private final LoginAccountRepository accounts;
    private final RoleRepository roles;
    private final AppPermissionRepository permissions;
    private final PasswordEncoder encoder;
    private final TransactionTemplate tx;

    public TestData(StaffUserRepository users, LoginAccountRepository accounts, RoleRepository roles,
                    AppPermissionRepository permissions, PasswordEncoder encoder, TransactionTemplate tx) {
        this.users = users;
        this.accounts = accounts;
        this.roles = roles;
        this.permissions = permissions;
        this.encoder = encoder;
        this.tx = tx;
    }

    public static String uniqueEmail(String prefix) {
        return prefix + "." + SEQ.incrementAndGet() + "." + UUID.randomUUID().toString().substring(0, 8) + "@test.outingco";
    }

    public Long user(String firstName) {
        return tx.execute(s -> users.save(new StaffUser(firstName, "Tester", uniqueEmail(firstName.toLowerCase()))).getId());
    }

    public Long localAccount(Long userId, String loginEmail, String password) {
        return tx.execute(s -> accounts.save(LoginAccount.local(userId, loginEmail, encoder.encode(password))).getId());
    }

    public Long microsoftAccount(Long userId, String loginEmail, String externalId) {
        return tx.execute(s -> accounts.save(LoginAccount.microsoft(userId, loginEmail, externalId)).getId());
    }

    public Long role(String name, List<Permission> granted) {
        return tx.execute(s -> {
            Role role = new Role(name + "-" + SEQ.incrementAndGet(), null);
            granted.forEach(p -> role.grant(permissions
                    .findByResourceAndFeatureAndAction(p.resource(), p.feature(), p.action()).orElseThrow()));
            return roles.save(role).getId();
        });
    }

    public void assign(Long userId, Long roleId) {
        tx.executeWithoutResult(s -> users.findById(userId).orElseThrow().assignRole(roles.findById(roleId).orElseThrow()));
    }

    /** User that satisfies the Admin definition, with one Local account. */
    public Long admin(String firstName, String loginEmail, String password) {
        Long userId = user(firstName);
        assign(userId, role("admin-min", AdminDefinition.MINIMUM_PERMISSIONS));
        localAccount(userId, loginEmail, password);
        return userId;
    }

    public AppPermission permission(Permission p) {
        return permissions.findByResourceAndFeatureAndAction(p.resource(), p.feature(), p.action()).orElseThrow();
    }
}
