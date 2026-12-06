package com.outingco.identity.service.access;

import com.outingco.identity.messaging.RevocationEventPublisher;
import com.outingco.identity.repository.UserAccessVersionRepository;
import java.util.Collection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Per-user access version (claim {@code ver}). Raising it makes every service refuse the user's existing access tokens
 * once the event arrives, so a client must refresh and receives the current effective permissions (UM-10, S7).
 * Must be called inside the transaction that changes the user's roles/grants/status, so the event and the change
 * commit together.
 */
@Service
public class UserAccessVersionService {

    public static final String PERMISSIONS_CHANGED = "PERMISSIONS_CHANGED";
    public static final String USER_DEACTIVATED = "USER_DEACTIVATED";
    public static final String USER_DELETED = "USER_DELETED";

    private final UserAccessVersionRepository versions;
    private final RevocationEventPublisher events;

    public UserAccessVersionService(UserAccessVersionRepository versions, RevocationEventPublisher events) {
        this.versions = versions;
        this.events = events;
    }

    public long current(Long userId) {
        return versions.currentVersion(userId);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public long raise(Long userId, String reason) {
        versions.increment(userId);
        long version = versions.currentVersion(userId);
        events.accessChanged(userId, version, reason);
        return version;
    }

    /**
     * For the CRUD slice: call for every user whose effective permissions changed (role assigned/removed, grant added/
     * removed on a role they hold, role deleted). Not called by this slice's own operations.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void permissionsChanged(Collection<Long> userIds) {
        userIds.stream().distinct().sorted().forEach(userId -> raise(userId, PERMISSIONS_CHANGED));
    }
}
