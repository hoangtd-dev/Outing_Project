package com.outingco.identity.controller;

import com.outingco.common.security.session.CurrentUser;
import com.outingco.identity.dto.response.MeResponse;
import com.outingco.identity.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/identity/me")
public class MeController {

    private final ProfileService profileService;

    public MeController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @Operation(summary = "My profile, roles, login accounts and effective permissions (UM-10, UM-11). No permission needed")
    @GetMapping
    public MeResponse me() {
        return profileService.getMyProfile(CurrentUser.require());
    }
}
