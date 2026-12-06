package com.outingco.identity.messaging.event;

import java.time.Instant;
import java.util.List;

/**
 * T03-6/T03-7 STUB (tester): payload of {@code identity.user.changed} with {@code type} PERMISSIONS_CHANGED
 * (key = user id): the user's full effective permission set after the change (A-110, A-218).
 */
public record UserPermissionsChangedEvent(String eventId, String type, Instant occurredAt, String userId,
                                          List<String> effectivePermissions, long version) {
}
