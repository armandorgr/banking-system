package com.banking.systema.common.security.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT validation properties shared by all services.
 *
 * <p>Exactly one source must be configured:
 * <ul>
 *   <li>{@code security.jwt.jwks-uri} — resource servers fetch the public key
 *       from the authorization-service JWKS endpoint.</li>
 *   <li>{@code security.jwt.public-key-path} — the authorization-service itself
 *       loads the public key from a local PEM file.</li>
 * </ul>
 */
@Data
@ConfigurationProperties(prefix = "security.jwt")
public class SecurityJwtProperties {

    /** JWKS endpoint URI (e.g. http://localhost:8080/.well-known/jwks.json). */
    private String jwksUri;

    /** Local path to the RSA public key PEM (e.g. classpath:keys/public.pem). */
    private String publicKeyPath;

    /** How often (in minutes) to refresh the cached key from the JWKS endpoint. Default: 60. */
    private long jwksRefreshMinutes = 60L;
}
