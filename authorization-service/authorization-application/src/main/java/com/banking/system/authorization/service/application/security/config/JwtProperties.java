package com.banking.system.authorization.service.application.security.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * JWT configuration bound from application.yml under the 'jwt' prefix.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /** Path to RSA private key PEM file (classpath:keys/private.pem) */
    private String privateKeyPath;

    /** Path to RSA public key PEM file (classpath:keys/public.pem) */
    private String publicKeyPath;

    /** Access token validity in seconds (default: 900 = 15 min) */
    private long accessTokenExpirationSeconds = 900L;

    /** Refresh token validity in days (default: 7) */
    private long refreshTokenExpirationDays = 7L;

    /** Cookie name used for the refresh token */
    private String refreshTokenCookieName = "refreshToken";

    /** Cookie domain (leave blank for localhost) */
    private String cookieDomain = "";
}
