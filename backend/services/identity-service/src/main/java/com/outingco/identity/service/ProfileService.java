package com.outingco.identity.service;

import com.outingco.common.security.session.AuthenticatedUser;
import com.outingco.identity.dto.response.MeResponse;

/** S5: "me" (UM-10, UM-11). */
public interface ProfileService {

    MeResponse getMyProfile(AuthenticatedUser caller);
}
