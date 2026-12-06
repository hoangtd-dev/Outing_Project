package com.outingco.identity.client;

import org.springframework.stereotype.Component;

/** T03-9 STUB (tester): REST adapter to client-service's case-manager client count (T04-2). */
@Component
public class ClientServiceCaseManagerClient implements CaseManagerClientPort {

    @Override
    public long countNonDeletedClients(Long caseManagerUserId) {
        throw new UnsupportedOperationException("T03-9 not implemented");
    }
}
