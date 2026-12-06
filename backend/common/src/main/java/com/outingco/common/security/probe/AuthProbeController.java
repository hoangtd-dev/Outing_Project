package com.outingco.common.security.probe;

import com.outingco.common.security.Permission;
import com.outingco.common.security.PermissionChecker;
import com.outingco.common.security.session.CurrentUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SVC-07: test-only functions present in every service, enabled ONLY with Spring profile {@code test}.
 * No business meaning. {@code /authenticated} needs a session; {@code /permission} additionally needs the seeded
 * permission configured in {@code outingco.security.probe.permission} ({@code Resource/Feature/Action}).
 */
@Profile("test")
@RestController
@RequestMapping("${outingco.security.probe.base-path}")
public class AuthProbeController {

    private final String serviceName;
    private final Permission requiredPermission;
    private final PermissionChecker permissionChecker;

    public AuthProbeController(@Value("${spring.application.name}") String serviceName,
                               @Value("${outingco.security.probe.permission}") String requiredPermission,
                               PermissionChecker permissionChecker) {
        this.serviceName = serviceName;
        this.requiredPermission = parse(requiredPermission);
        this.permissionChecker = permissionChecker;
    }

    @GetMapping("/authenticated")
    public AuthProbeResponse authenticated() {
        return new AuthProbeResponse(serviceName, "authenticated", CurrentUser.require().userId());
    }

    @GetMapping("/permission")
    public AuthProbeResponse permission() {
        permissionChecker.require(requiredPermission);
        return new AuthProbeResponse(serviceName, requiredPermission.toAuthority(), CurrentUser.require().userId());
    }

    private static Permission parse(String authority) {
        String[] parts = authority.split("/");
        if (parts.length != 3) {
            throw new IllegalStateException("outingco.security.probe.permission must be Resource/Feature/Action: " + authority);
        }
        return new Permission(parts[0].trim(), parts[1].trim(), parts[2].trim());
    }
}
