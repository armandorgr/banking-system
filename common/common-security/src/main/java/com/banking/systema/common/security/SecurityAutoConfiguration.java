package com.banking.systema.common.security;

import com.banking.systema.common.security.config.SecurityJwtProperties;
import com.banking.systema.common.security.filter.JwtAuthenticationFilter;
import com.banking.systema.common.security.jwks.JwksClient;
import com.banking.systema.common.security.query.RevokedTokenQueryHelper;
import com.banking.systema.common.security.validator.RsaTokenValidator;
import com.banking.systema.common.security.validator.TokenValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ResourceLoader;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(SecurityJwtProperties.class)
public class SecurityAutoConfiguration {

    // ── JWT Authentication Filter ───────────────────────────────────────────

    @Bean
    @ConditionalOnMissingBean
    public JwtAuthenticationFilter jwtAuthenticationFilter(TokenValidator tokenValidator, RevokedTokenQueryHelper revokedTokenQueryHelper){
        return new JwtAuthenticationFilter(tokenValidator, revokedTokenQueryHelper);
    }

    // ── JWKS Client (for resource servers) ──────────────────────────────────

    @Bean
    @ConditionalOnProperty(prefix = "security.jwt", name = "jwks-uri")
    @ConditionalOnMissingBean
    public JwksClient jwksClient(SecurityJwtProperties properties) {
        log.info("Creating JwksClient for URI: {}", properties.getJwksUri());
        return new JwksClient(properties.getJwksUri(), properties.getJwksRefreshMinutes());
    }

    // ── TokenValidator from JWKS endpoint ───────────────────────────────────

    @Bean
    @ConditionalOnProperty(prefix = "security.jwt", name = "jwks-uri")
    @ConditionalOnMissingBean(TokenValidator.class)
    public TokenValidator jwksTokenValidator(JwksClient jwksClient) {
        log.info("Creating RsaTokenValidator with JWKS-backed public key");
        return new RsaTokenValidator(jwksClient::getPublicKey);
    }

    // ── TokenValidator from local PEM file ──────────────────────────────────

    @Bean
    @ConditionalOnProperty(prefix = "security.jwt", name = "public-key-path")
    @ConditionalOnMissingBean(TokenValidator.class)
    public TokenValidator localTokenValidator(SecurityJwtProperties properties,
                                              ResourceLoader resourceLoader) {
        log.info("Creating RsaTokenValidator with local public key: {}",
                properties.getPublicKeyPath());

        PublicKey publicKey = loadPublicKey(properties.getPublicKeyPath(), resourceLoader);
        return new RsaTokenValidator(() -> publicKey);
    }

    // ── Private helpers ─────────────────────────────────────────────────────

    private PublicKey loadPublicKey(String path, ResourceLoader resourceLoader) {
        try (InputStream is = resourceLoader.getResource(path).getInputStream()) {
            String pem = new String(is.readAllBytes(), StandardCharsets.UTF_8)
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] decoded = Base64.getDecoder().decode(pem);
            return KeyFactory.getInstance("RSA")
                    .generatePublic(new X509EncodedKeySpec(decoded));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load public key from: " + path, e);
        }
    }
}
