package com.outingco.identity.support;

import com.outingco.common.security.Permission;
import com.outingco.common.security.session.AuthenticatedUser;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

/** Unit-test helper: puts an authenticated caller with the given permissions in the security context. */
public final class TestSecurity {

    private TestSecurity() {
    }

    public static void signIn(Long userId, Permission... permissions) {
        Set<String> authorities = Arrays.stream(permissions).map(Permission::toAuthority).collect(Collectors.toSet());
        var principal = new AuthenticatedUser(userId.toString(), "11", "s", authorities);
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                principal, null, authorities.stream().map(SimpleGrantedAuthority::new).toList()));
    }

    public static void clear() {
        SecurityContextHolder.clearContext();
    }
}
