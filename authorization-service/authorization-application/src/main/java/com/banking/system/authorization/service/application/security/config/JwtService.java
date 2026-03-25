package com.banking.system.authorization.service.application.security.config;

import com.banking.system.authorization.service.application.service.JwtPort;
import com.banking.system.authorization.service.application.service.RefreshTokenPort;
import com.banking.system.authorization.service.domain.entity.User;
import com.banking.systema.common.security.validator.TokenValidator;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

/**
 * JWT Service: generates access tokens with RSA private key,
 * validates them with RSA public key, and exposes the JWKS public key.
 *
 * Also implements {@link JwtPort} and {@link RefreshTokenPort} for the application-service layer.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService implements JwtPort, RefreshTokenPort, TokenValidator {

    private final JwtProperties  jwtProperties;
    private final ResourceLoader resourceLoader;

    private PrivateKey privateKey;
    private PublicKey  publicKey;

    // SecureRandom for refresh token generation
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @PostConstruct
    public void loadKeys() {
        try {
            privateKey = loadPrivateKey(jwtProperties.getPrivateKeyPath());
            publicKey  = loadPublicKey(jwtProperties.getPublicKeyPath());
            log.info("RSA keys loaded successfully.");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load RSA keys", e);
        }
    }

    // ── JwtPort ──────────────────────────────────────────────────────────────

    @Override
    public String generateAccessToken(User user) {
        Instant now    = Instant.now();
        Instant expiry = now.plusSeconds(jwtProperties.getAccessTokenExpirationSeconds());

        return Jwts.builder()
                .id(UUID.randomUUID().toString())           // JTI claim
                .subject(user.getId().getValue().toString())
                .claim("email", user.getEmail().getValue())
                .claim("role",  user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(privateKey)
                .compact();
    }

    @Override
    public Long getAccessTokenExpirationSeconds() {
        return jwtProperties.getAccessTokenExpirationSeconds();
    }

    // ── RefreshTokenPort ─────────────────────────────────────────────────────

    @Override
    public String generateRawToken() {
        byte[] bytes = new byte[64];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // ── Validation ───────────────────────────────────────────────────────────

    /**
     * Parses and validates a JWT. Returns null if invalid.
     */
    @Override
    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(publicKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Extracts the JTI claim from a raw token string without full validation.
     * Used during logout to obtain the JTI before verification.
     */
    public String extractJti(String token) {
        Claims claims = parseToken(token);
        return claims != null ? claims.getId() : null;
    }

    /**
     * Extracts the expiration as a ZonedDateTime.
     */
    public java.time.ZonedDateTime extractExpiration(String token) {
        Claims claims = parseToken(token);
        if (claims == null) return null;
        return claims.getExpiration()
                .toInstant()
                .atZone(java.time.ZoneOffset.UTC);
    }

    // ── JWKS ─────────────────────────────────────────────────────────────────

    public PublicKey getPublicKey() {
        return publicKey;
    }

    /**
     * Returns a minimal JWKS representation of the public key.
     */
    public Map<String, Object> getJwks() {
        java.security.interfaces.RSAPublicKey rsaKey =
                (java.security.interfaces.RSAPublicKey) publicKey;

        Map<String, Object> jwk = Map.of(
                "kty", "RSA",
                "use", "sig",
                "alg", "RS256",
                "n",   Base64.getUrlEncoder().withoutPadding()
                             .encodeToString(rsaKey.getModulus().toByteArray()),
                "e",   Base64.getUrlEncoder().withoutPadding()
                             .encodeToString(rsaKey.getPublicExponent().toByteArray())
        );
        return Map.of("keys", new Object[]{jwk});
    }

    // ── Private key loading ───────────────────────────────────────────────────

    private PrivateKey loadPrivateKey(String path) throws Exception {
        String pem = readPem(path)
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(pem);
        return KeyFactory.getInstance("RSA")
                .generatePrivate(new PKCS8EncodedKeySpec(decoded));
    }

    private PublicKey loadPublicKey(String path) throws Exception {
        String pem = readPem(path)
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(pem);
        return KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(decoded));
    }

    private String readPem(String resourcePath) throws Exception {
        try (InputStream is = resourceLoader.getResource(resourcePath).getInputStream()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
