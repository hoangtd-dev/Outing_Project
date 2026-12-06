package com.outingco.common.security.session;

import com.outingco.common.exception.ErrorCode;
import com.outingco.common.exception.ServiceUnavailableException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * SVC-01/02/04/05 for every service: each request carrying an access token is resolved by the
 * {@link SessionIntrospector} (locally, without calling identity-service) before any business code runs. Outcomes:
 * <ul>
 *   <li>usable session -> authenticated principal with effective permissions as authorities</li>
 *   <li>invalid/expired/revoked/outdated token -> 401 UNAUTHENTICATED</li>
 *   <li>revocation state cannot be confirmed -> 503 SERVICE_UNAVAILABLE (fail closed, session untouched)</li>
 * </ul>
 * Requests without a token continue unauthenticated, so the entry point answers 401 on protected paths.
 * Public paths (ping/health/login/logout/refresh/JWKS) are never introspected.
 */
public class SessionAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(SessionAuthenticationFilter.class);

    private final SessionIntrospector introspector;
    private final RequestMatcher publicPaths;
    private final SecurityErrorWriter errorWriter;

    public SessionAuthenticationFilter(SessionIntrospector introspector, RequestMatcher publicPaths,
                                       SecurityErrorWriter errorWriter) {
        this.introspector = introspector;
        this.publicPaths = publicPaths;
        this.errorWriter = errorWriter;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return publicPaths.matches(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = BearerTokens.resolve(request);
        if (token == null) {
            chain.doFilter(request, response);
            return;
        }
        Optional<AuthenticatedUser> caller;
        try {
            caller = introspector.introspect(token);
        } catch (ServiceUnavailableException ex) {
            log.warn("Session check unavailable for {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getInternalReason());
            errorWriter.write(request, response, ErrorCode.SERVICE_UNAVAILABLE);
            return;
        } catch (RuntimeException ex) {
            // Any other failure also means the state is unknown: fail closed, never "unauthenticated" (SVC-05).
            log.warn("Session check failed for {} {}", request.getMethod(), request.getRequestURI(), ex);
            errorWriter.write(request, response, ErrorCode.SERVICE_UNAVAILABLE);
            return;
        }
        if (caller.isEmpty()) {
            errorWriter.write(request, response, ErrorCode.UNAUTHENTICATED);
            return;
        }
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(toAuthentication(caller.get()));
        SecurityContextHolder.setContext(context);
        try {
            chain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private static UsernamePasswordAuthenticationToken toAuthentication(AuthenticatedUser user) {
        var authorities = user.permissions().stream().map(SimpleGrantedAuthority::new).toList();
        return UsernamePasswordAuthenticationToken.authenticated(user, null, authorities);
    }
}
