package com.outingco.identity.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.outingco.identity.entity.Credential;
import com.outingco.identity.repository.OutboxEventRepository;
import java.time.Clock;
import org.springframework.stereotype.Component;

/** T12-2 STUB (tester): records credential-changed events (§4 side effects) in the transactional outbox. */
@Component
public class CredentialEventPublisher {

    public static final String CREDENTIAL_CHANGED_TOPIC = "identity.credential.changed";

    private final OutboxEventRepository outbox;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public CredentialEventPublisher(OutboxEventRepository outbox, ObjectMapper objectMapper, Clock clock) {
        this.outbox = outbox;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    /** change = CREATED, UPDATED, VERIFIED, REVOKED, DELETED. Payload carries staffUserId, never the number. */
    public void credentialChanged(Credential credential, String change) {
        throw new UnsupportedOperationException("T12-2 not implemented");
    }
}
