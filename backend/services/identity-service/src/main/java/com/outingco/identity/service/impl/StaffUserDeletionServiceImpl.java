package com.outingco.identity.service.impl;

import com.outingco.common.security.PermissionChecker;
import com.outingco.identity.client.CaseManagerClientPort;
import com.outingco.identity.messaging.UserEventPublisher;
import com.outingco.identity.repository.StaffUserRepository;
import com.outingco.identity.service.AuditRecorder;
import com.outingco.identity.service.StaffUserDeletionService;
import com.outingco.identity.service.access.UserAccessVersionService;
import com.outingco.identity.service.admin.AdminLockoutPolicy;
import com.outingco.identity.service.session.SessionRevocationService;
import java.time.Clock;
import org.springframework.stereotype.Service;

/** T03-3 / T03-9 STUB (tester). */
@Service
public class StaffUserDeletionServiceImpl implements StaffUserDeletionService {

    private final StaffUserRepository users;
    private final AdminLockoutPolicy lockoutPolicy;
    private final SessionRevocationService revocation;
    private final UserAccessVersionService accessVersions;
    private final PermissionChecker permissionChecker;
    private final AuditRecorder audit;
    private final UserEventPublisher events;
    private final CaseManagerClientPort caseManagerClients;
    private final Clock clock;

    public StaffUserDeletionServiceImpl(StaffUserRepository users, AdminLockoutPolicy lockoutPolicy,
                                        SessionRevocationService revocation, UserAccessVersionService accessVersions,
                                        PermissionChecker permissionChecker, AuditRecorder audit,
                                        UserEventPublisher events, CaseManagerClientPort caseManagerClients,
                                        Clock clock) {
        this.users = users;
        this.lockoutPolicy = lockoutPolicy;
        this.revocation = revocation;
        this.accessVersions = accessVersions;
        this.permissionChecker = permissionChecker;
        this.audit = audit;
        this.events = events;
        this.caseManagerClients = caseManagerClients;
        this.clock = clock;
    }

    @Override
    public void delete(Long userId) {
        throw new UnsupportedOperationException("T03-3 not implemented");
    }
}
