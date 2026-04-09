package com.banking.systema.common.security.jwks;

import lombok.extern.slf4j.Slf4j;

import java.math.BigInteger;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight client that fetches and caches an RSA public key from a
 * JWKS (JSON Web Key Set) endpoint.
 *
 * <p>Thread-safe. The cached key is refreshed after {@code refreshMinutes}
 * have elapsed since the last successful fetch.
 */
@Slf4j
public class JwksClient {

    private static final Pattern N_PATTERN = Pattern.compile("\"n\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern E_PATTERN = Pattern.compile("\"e\"\\s*:\\s*\"([^\"]+)\"");

    private final String jwksUri;
    private final long refreshMinutes;
    private final HttpClient httpClient;

    private volatile PublicKey cachedKey;
    private volatile Instant lastFetch = Instant.EPOCH;

    public JwksClient(String jwksUri, long refreshMinutes) {
        this.jwksUri = jwksUri;
        this.refreshMinutes = refreshMinutes;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    /**
     * Returns the RSA public key, fetching from the JWKS endpoint if needed.
     *
     * @throws IllegalStateException if the key cannot be retrieved or parsed
     */
    public PublicKey getPublicKey() {
        if (cachedKey != null && Instant.now().isBefore(lastFetch.plusSeconds(refreshMinutes * 60))) {
            return cachedKey;
        }
        synchronized (this) {
            // Double-check after lock
            if (cachedKey != null && Instant.now().isBefore(lastFetch.plusSeconds(refreshMinutes * 60))) {
                return cachedKey;
            }
            return fetchAndCache();
        }
    }

    private PublicKey fetchAndCache() {
        try {
            log.info("Fetching JWKS from '{}'", jwksUri);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(jwksUri))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new IllegalStateException("JWKS endpoint returned HTTP " + response.statusCode());
            }

            String body = response.body();
            cachedKey = parseRsaPublicKey(body);
            lastFetch = Instant.now();

            log.info("RSA public key fetched and cached successfully from JWKS endpoint");
            return cachedKey;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while fetching JWKS", e);
        } catch (Exception e) {
            // If we have a stale key, return it instead of failing
            if (cachedKey != null) {
                log.warn("Failed to refresh JWKS, using cached key: {}", e.getMessage());
                return cachedKey;
            }
            throw new IllegalStateException("Failed to fetch JWKS from '" + jwksUri + "'", e);
        }
    }

    /**
     * Parses the first RSA key from a JWKS JSON response.
     * Uses simple regex to avoid adding a JSON dependency to this module.
     */
    private PublicKey parseRsaPublicKey(String jwksJson) throws Exception {
        Matcher nMatcher = N_PATTERN.matcher(jwksJson);
        Matcher eMatcher = E_PATTERN.matcher(jwksJson);

        if (!nMatcher.find() || !eMatcher.find()) {
            throw new IllegalStateException("JWKS response does not contain 'n' and 'e' fields");
        }

        byte[] nBytes = Base64.getUrlDecoder().decode(nMatcher.group(1));
        byte[] eBytes = Base64.getUrlDecoder().decode(eMatcher.group(1));

        BigInteger modulus = new BigInteger(1, nBytes);
        BigInteger exponent = new BigInteger(1, eBytes);

        RSAPublicKeySpec spec = new RSAPublicKeySpec(modulus, exponent);
        return KeyFactory.getInstance("RSA").generatePublic(spec);
    }
}
