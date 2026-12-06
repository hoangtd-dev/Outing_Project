package com.outingco.identity.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.outingco.common.security.revocation.IdentityTopics;
import com.outingco.common.security.revocation.SessionRevokedEvent;
import com.outingco.common.security.revocation.UserAccessChangedEvent;
import com.outingco.identity.entity.OutboxEvent;
import com.outingco.identity.repository.OutboxEventRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Records revocation events in the outbox, inside the caller's transaction (MANDATORY): the event exists iff the state
 * change committed. {@link OutboxRelay} ships them to Kafka. Topic/payload contract: {@link IdentityTopics}.
 */
@Component
public class RevocationEventPublisher {

    private final OutboxEventRepository outbox;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public RevocationEventPublisher(OutboxEventRepository outbox, ObjectMapper objectMapper, Clock clock) {
        this.outbox = outbox;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void sessionsRevoked(Long userId, List<String> sessionIds, String reason) {
        if (sessionIds.isEmpty()) {
            return;
        }
        Instant now = clock.instant();
        String eventId = UUID.randomUUID().toString();
        store(eventId, IdentityTopics.SESSION_REVOKED, userId,
                new SessionRevokedEvent(eventId, now, String.valueOf(userId), sessionIds, reason), now);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void accessChanged(Long userId, long accessVersion, String reason) {
        Instant now = clock.instant();
        String eventId = UUID.randomUUID().toString();
        store(eventId, IdentityTopics.USER_ACCESS_CHANGED, userId,
                new UserAccessChangedEvent(eventId, now, String.valueOf(userId), accessVersion, reason), now);
    }

    private void store(String eventId, String topic, Long userId, Object payload, Instant now) {
        try {
            outbox.save(new OutboxEvent(eventId, topic, String.valueOf(userId), objectMapper.writeValueAsString(payload), now));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Cannot serialise " + topic + " event", ex);
        }
    }
}
