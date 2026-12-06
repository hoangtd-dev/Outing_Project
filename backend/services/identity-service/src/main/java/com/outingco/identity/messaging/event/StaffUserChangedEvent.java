package com.outingco.identity.messaging.event;

import java.time.Instant;
import java.time.LocalDate;

/**
 * T03-1 STUB (tester): payload of {@code identity.user.changed} (key = user id). {@code type} is CREATED or UPDATED.
 * Consumers apply the latest received state (A-218), ordered by {@code version}.
 */
public record StaffUserChangedEvent(String eventId, String type, Instant occurredAt, String userId,
                                    String firstName, String lastName, String email, LocalDate dateOfBirth,
                                    String phone, boolean active, long version) {
}
