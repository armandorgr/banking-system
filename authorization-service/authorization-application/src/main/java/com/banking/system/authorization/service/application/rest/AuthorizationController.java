package com.banking.system.authorization.service.application.rest;

import com.banking.system.authorization.service.application.exception.InvalidTokenException;
import com.banking.system.authorization.service.application.security.config.JwtProperties;
import com.banking.system.authorization.service.application.security.config.JwtService;
import com.banking.system.authorization.service.application.service.port.input.service.AuthorizationCommandService;
import com.banking.system.authorization.service.application.service.dto.request.LoginRequest;
import com.banking.system.authorization.service.application.service.dto.request.RegisterRequest;
import com.banking.system.authorization.service.application.service.dto.response.LoginResponse;
import com.banking.system.authorization.service.application.service.dto.response.RefreshResponse;
import com.banking.system.authorization.service.application.service.dto.response.RegisterResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Map;

/**
 * REST controller for all authentication endpoints.
 *
 * <pre>
 *   POST /.well-known/jwks.json  – returns RSA public key
 *   POST /api/v1/auth/register   – user registration
 *   POST /api/v1/auth/login      – login (sets refresh token cookie)
 *   POST /api/v1/auth/logout     – logout (clears cookie, blacklists token)
 *   POST /api/v1/auth/refresh    – issues new access token from refresh cookie
 * </pre>
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class AuthorizationController {

    private final AuthorizationCommandService commandService;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    // ── JWKS ─────────────────────────────────────────────────────────────────

    @GetMapping("/.well-known/jwks.json")
    public ResponseEntity<Map<String, Object>> jwks() {
        return ResponseEntity.ok(jwtService.getJwks());
    }

    // ── Register ─────────────────────────────────────────────────────────────

    @PostMapping("/api/v1/auth/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response = commandService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    @PostMapping("/api/v1/auth/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse httpResponse) {

        LoginResponse response = commandService.login(request);
        String rawRefresh = commandService.getLastRefreshToken();

        addRefreshTokenCookie(httpResponse, rawRefresh,
                (int) (jwtProperties.getRefreshTokenExpirationDays() * 86400));

        return ResponseEntity.ok(response);
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    @PostMapping("/api/v1/auth/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request,
                                       HttpServletResponse response) {

        String refreshToken = extractCookieValue(request,
                jwtProperties.getRefreshTokenCookieName());

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String accessToken = authHeader.substring(7);
            String jti = jwtService.extractJti(accessToken);
            ZonedDateTime exp = jwtService.extractExpiration(accessToken);

            if (jti != null && refreshToken != null) {
                commandService.logout(refreshToken, jti, exp);
                clearRefreshTokenCookie(response);
            } else {
                throw new InvalidTokenException("The refresh token is invalid or is not present at all");
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.noContent().build();
    }

    // ── Refresh ───────────────────────────────────────────────────────────────

    @PostMapping("/api/v1/auth/refresh")
    public ResponseEntity<RefreshResponse> refresh(HttpServletRequest request) {

        String refreshToken = extractCookieValue(request,
                jwtProperties.getRefreshTokenCookieName());

        if (refreshToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        RefreshResponse response = commandService.refresh(refreshToken);
        return ResponseEntity.ok(response);
    }

    // ── Cookie helpers ────────────────────────────────────────────────────────

    private void addRefreshTokenCookie(HttpServletResponse response,
                                       String token,
                                       int maxAgeSeconds) {
        Cookie cookie = new Cookie(jwtProperties.getRefreshTokenCookieName(), token);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(maxAgeSeconds);
        if (!jwtProperties.getCookieDomain().isBlank()) {
            cookie.setDomain(jwtProperties.getCookieDomain());
        }
        response.addCookie(cookie);
    }

    private void clearRefreshTokenCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(jwtProperties.getRefreshTokenCookieName(), "");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    private String extractCookieValue(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        return Arrays.stream(cookies)
                .filter(c -> name.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }
}
