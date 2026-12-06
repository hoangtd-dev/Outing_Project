package com.outingco.identity.service.admin;

import com.outingco.common.exception.BusinessRuleException;
import com.outingco.identity.entity.LockoutGuard;
import com.outingco.identity.repository.LockoutGuardRepository;
import com.outingco.identity.repository.LoginAccountRepository;
import com.outingco.identity.repository.StaffUserRepository;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * XF-02.6 / BR-3 / BR-3.1: never let the number of Admins (Glossary, A-48) reach 0.
 *
 * <p>Atomicity: every operation that can reduce the Admin count first calls {@link #lock()}, which takes a row lock
 * on a single guard row. Concurrent operations therefore run one after another, and each recomputes the Admin set
 * from committed data (READ COMMITTED) after obtaining the lock - two operations can never both succeed if together
 * they would leave no Admin (AC-UM-26, AC-UM-34). The CRUD slice must use the same guard (gỡ role, delete role...).
 */
@Component
public class AdminLockoutPolicy {

    static final String LAST_ADMIN_MESSAGE =
            "This action is blocked: it would leave the system without any Admin (XF-02.6)";
    static final String OWN_LAST_ACCOUNT_MESSAGE =
            "This action is blocked: you cannot delete your own last login account while you are an Admin (BR-3.1)";

    private final LockoutGuardRepository guard;
    private final StaffUserRepository users;
    private final LoginAccountRepository accounts;

    public AdminLockoutPolicy(LockoutGuardRepository guard, StaffUserRepository users, LoginAccountRepository accounts) {
        this.guard = guard;
        this.users = users;
        this.accounts = accounts;
    }

    /** Must be the first database access of the caller's transaction. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void lock() {
        guard.lock(LockoutGuard.SINGLETON_ID)
                .orElseThrow(() -> new IllegalStateException("lockout_guard row missing (migration V2)"));
    }

    /** Deactivating/deleting {@code userId} would remove an Admin; block if it is the last one. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void checkUserCanStopBeingAdmin(Long userId) {
        List<Long> admins = currentAdmins();
        if (admins.contains(userId) && admins.size() == 1) {
            throw new BusinessRuleException(LAST_ADMIN_MESSAGE);
        }
    }

    /** Deleting one login account of {@code ownerUserId}, performed by {@code actorUserId}. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void checkLoginAccountCanBeDeleted(Long ownerUserId, Long actorUserId) {
        List<Long> admins = currentAdmins();
        boolean removesAdminStatus = admins.contains(ownerUserId) && accounts.countByUserId(ownerUserId) == 1;
        if (!removesAdminStatus) {
            return;
        }
        if (ownerUserId.equals(actorUserId)) {
            throw new BusinessRuleException(OWN_LAST_ACCOUNT_MESSAGE);
        }
        if (admins.size() == 1) {
            throw new BusinessRuleException(LAST_ADMIN_MESSAGE);
        }
    }

    private List<Long> currentAdmins() {
        return users.findAdminUserIds(AdminDefinition.MINIMUM_AUTHORITIES, AdminDefinition.MINIMUM_AUTHORITIES.size());
    }

    /** T03-7 STUB (tester): removing {@code roleId} from {@code userId}, done by {@code actorUserId} (AC-UM-23/29/35). */
    @Transactional(propagation = Propagation.MANDATORY)
    public void checkRoleCanBeRemovedFromUser(Long userId, Long roleId, Long actorUserId) {
        throw new UnsupportedOperationException("T03-7 not implemented");
    }

    /** T03-6 STUB (tester): removing a permission of the minimum set from {@code roleId} (AC-UM-28). */
    @Transactional(propagation = Propagation.MANDATORY)
    public void checkPermissionCanBeRevokedFromRole(Long roleId, Long permissionId) {
        throw new UnsupportedOperationException("T03-6 not implemented");
    }

    /** T03-6 STUB (tester): deleting {@code roleId} (AC-UM-28). */
    @Transactional(propagation = Propagation.MANDATORY)
    public void checkRoleCanBeDeleted(Long roleId) {
        throw new UnsupportedOperationException("T03-6 not implemented");
    }
}
