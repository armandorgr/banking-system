package com.banking.systema.common.security.filter;

import com.banking.systema.common.security.query.RevokedTokenQueryHelper;
import com.banking.systema.common.security.validator.TokenValidator;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.security.sasl.AuthenticationException;
import java.io.IOException;
import java.util.List;

/**
 * JWT Authentication Filter.
 *
 * <ol>
 *   <li>Extracts Bearer token from Authorization header.</li>
 *   <li>Validates signature and expiry via JwtService.</li>
 *   <li>Checks the JTI against the revoked_tokens blacklist.</li>
 *   <li>Sets the SecurityContext if all checks pass.</li>
 * </ol>
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private final TokenValidator tokenValidator;
    private final RevokedTokenQueryHelper revokedTokenQueryHelper;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token  = authHeader.substring(BEARER_PREFIX.length());
        Claims claims = tokenValidator.parseToken(token);

        if (claims == null) {
            log.warn("Invalid or expired JWT — skipping authentication");
            filterChain.doFilter(request, response);
            return;
        }

        // Blacklist check
        String jti = claims.getId();
        if (jti != null && revokedTokenQueryHelper.existsByJti(jti)) {
            log.warn("Rejected revoked token: jti='{}'", jti);
            filterChain.doFilter(request, response);
            return;
        }

        // Set authentication in SecurityContext
        String role        = claims.get("role", String.class);
        String subject     = claims.getSubject();
        var authorities    = List.of(new SimpleGrantedAuthority("ROLE_" + role));

        var authentication = new UsernamePasswordAuthenticationToken(
                subject, null, authorities);
        authentication.setDetails(claims);

        SecurityContextHolder.getContext().setAuthentication(authentication);
        log.info("Authenticated userId='{}' role='{}'", subject, role);

        filterChain.doFilter(request, response);
    }
}
