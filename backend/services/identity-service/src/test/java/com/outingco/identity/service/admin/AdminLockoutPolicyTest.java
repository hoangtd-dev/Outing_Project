package com.outingco.identity.service.admin;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.outingco.common.exception.BusinessRuleException;
import com.outingco.identity.repository.LockoutGuardRepository;
import com.outingco.identity.repository.LoginAccountRepository;
import com.outingco.identity.repository.StaffUserRepository;
import java.util.List;
import org.junit.jupiter.api.Test;

class AdminLockoutPolicyTest {

    private final StaffUserRepository users = mock(StaffUserRepository.class);
    private final LoginAccountRepository accounts = mock(LoginAccountRepository.class);
    private final AdminLockoutPolicy policy = new AdminLockoutPolicy(mock(LockoutGuardRepository.class), users, accounts);

    private void admins(Long... ids) {
        when(users.findAdminUserIds(anyCollection(), anyLong())).thenReturn(List.of(ids));
    }

    @Test
    void lastAdminCannotBeDeactivated() {
        admins(1L);
        assertThatThrownBy(() -> policy.checkUserCanStopBeingAdmin(1L)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void adminCanBeDeactivatedWhenAnotherAdminRemains() {
        admins(1L, 2L);
        assertThatCode(() -> policy.checkUserCanStopBeingAdmin(1L)).doesNotThrowAnyException();
    }

    @Test
    void nonAdminIsNeverBlocked() {
        admins(1L);
        assertThatCode(() -> policy.checkUserCanStopBeingAdmin(3L)).doesNotThrowAnyException();
    }

    @Test
    void lastAccountOfLastAdminCannotBeDeletedByAnyone() {
        admins(1L);
        when(accounts.countByUserId(1L)).thenReturn(1L);
        assertThatThrownBy(() -> policy.checkLoginAccountCanBeDeleted(1L, 9L)).hasMessageContaining("XF-02.6");
        assertThatThrownBy(() -> policy.checkLoginAccountCanBeDeleted(1L, 1L)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void adminCannotDeleteOwnLastAccountEvenIfOtherAdminsExist() {
        admins(1L, 2L);
        when(accounts.countByUserId(1L)).thenReturn(1L);
        assertThatThrownBy(() -> policy.checkLoginAccountCanBeDeleted(1L, 1L)).hasMessageContaining("BR-3.1");
        assertThatCode(() -> policy.checkLoginAccountCanBeDeleted(1L, 2L)).doesNotThrowAnyException();
    }

    @Test
    void adminWithTwoAccountsCanDeleteOne() {
        admins(1L);
        when(accounts.countByUserId(1L)).thenReturn(2L);
        assertThatCode(() -> policy.checkLoginAccountCanBeDeleted(1L, 1L)).doesNotThrowAnyException();
    }
}
