package com.outingco.identity.service;

/** T03-3 STUB (tester): UM-01 delete, UM-05, BR-3, BR-4, A-68, XF-02.6; T03-9 adds XF-02.3. */
public interface StaffUserDeletionService {

    /**
     * Requires User / Staff users / View (else not found) and Delete (else permission denied). Soft delete; revokes
     * every session; login accounts are kept (A-68); publishes "user deleted". Blocked (BusinessRuleException) for
     * self delete, last Admin, or while the user is case manager of non-deleted clients (T03-9).
     */
    void delete(Long userId);
}
