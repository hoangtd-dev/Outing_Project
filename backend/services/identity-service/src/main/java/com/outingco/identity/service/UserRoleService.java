package com.outingco.identity.service;

/** T03-7 STUB (tester): UM-09 assign/remove role, XF-02.6, GEN-01. */
public interface UserRoleService {

    /** Requires User / Staff users / View (else not found) and Role / Roles & permissions / Assign. */
    void assign(Long userId, Long roleId);

    /** Same permissions as assign. Blocked when it would leave no Admin or removes the caller's own admin status. */
    void remove(Long userId, Long roleId);
}
