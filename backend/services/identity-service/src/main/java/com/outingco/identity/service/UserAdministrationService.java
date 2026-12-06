package com.outingco.identity.service;

import com.outingco.identity.dto.response.UserStatusResponse;

/** S11: minimal admin operations needed to exercise session revocation (AUTH-27..30). */
public interface UserAdministrationService {

    UserStatusResponse deactivate(Long userId);

    UserStatusResponse reactivate(Long userId);

    void deleteLoginAccount(Long userId, Long loginAccountId);
}
