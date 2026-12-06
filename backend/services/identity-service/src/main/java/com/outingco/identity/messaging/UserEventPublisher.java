package com.outingco.identity.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.outingco.identity.entity.StaffUser;
import com.outingco.identity.repository.OutboxEventRepository;
import java.time.Clock;
import org.springframework.stereotype.Component;

/** T03-1 STUB (tester): records user created/updated events in the transactional outbox. */
@Component
public class UserEventPublisher {

    public static final String USER_CHANGED_TOPIC = "identity.user.changed";

    private final OutboxEventRepository outbox;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public UserEventPublisher(OutboxEventRepository outbox, ObjectMapper objectMapper, Clock clock) {
        this.outbox = outbox;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    public void userCreated(StaffUser user) {
        throw new UnsupportedOperationException("T03-1 not implemented");
    }

    public void userUpdated(StaffUser user) {
        throw new UnsupportedOperationException("T03-1 not implemented");
    }

    /** T03-3 STUB (tester): type DELETED, same payload as created/updated. */
    public void userDeleted(StaffUser user) {
        throw new UnsupportedOperationException("T03-3 not implemented");
    }

    /** T03-8 STUB (tester): type DEACTIVATED, active = false. */
    public void userDeactivated(StaffUser user) {
        throw new UnsupportedOperationException("T03-8 not implemented");
    }

    /** T03-8 STUB (tester): type REACTIVATED, active = true. */
    public void userReactivated(StaffUser user) {
        throw new UnsupportedOperationException("T03-8 not implemented");
    }

    /** T03-6/T03-7 STUB (tester): type PERMISSIONS_CHANGED, see {@code UserPermissionsChangedEvent}. */
    public void permissionsChanged(Long userId, java.util.Collection<String> effectivePermissions) {
        throw new UnsupportedOperationException("T03-6 not implemented");
    }
}
