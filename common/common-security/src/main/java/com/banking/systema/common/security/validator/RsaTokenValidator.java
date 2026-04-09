package com.banking.systema.common.security.validator;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;

import java.security.PublicKey;
import java.util.function.Supplier;

/**
 * RSA-based {@link TokenValidator} implementation.
 *
 * <p>Validates JWT signatures using an RSA public key obtained from a
 * {@link Supplier}. This indirection allows the key to be loaded from
 * different sources:
 * <ul>
 *   <li>A local PEM file (authorization-service).</li>
 *   <li>A remote JWKS endpoint via {@link com.banking.systema.common.security.jwks.JwksClient}
 *       (all other resource servers).</li>
 * </ul>
 */
@Slf4j
public class RsaTokenValidator implements TokenValidator {

    private final Supplier<PublicKey> publicKeySupplier;

    public RsaTokenValidator(Supplier<PublicKey> publicKeySupplier) {
        this.publicKeySupplier = publicKeySupplier;
    }

    @Override
    public Claims parseToken(String token) {
        try {
            PublicKey key = publicKeySupplier.get();
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return null;
        }
    }
}
