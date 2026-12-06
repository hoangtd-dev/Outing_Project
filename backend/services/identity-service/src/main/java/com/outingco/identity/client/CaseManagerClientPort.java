package com.outingco.identity.client;

/** T03-9 STUB (tester): port to client-service (T04-2 count API). */
public interface CaseManagerClientPort {

    /** Number of non-deleted clients (Active and inactive) whose current case manager is {@code userId} (A-21). */
    long countNonDeletedClients(Long caseManagerUserId);
}
