package com.banking.system.authorization.service.application.service.port.input.service;

import com.banking.system.authorization.service.application.service.dto.request.LoginRequest;
import com.banking.system.authorization.service.application.service.dto.request.RegisterRequest;
import com.banking.system.authorization.service.application.service.dto.response.LoginResponse;
import com.banking.system.authorization.service.application.service.dto.response.RefreshResponse;
import com.banking.system.authorization.service.application.service.dto.response.RegisterResponse;

/**
 * Input port: primary use-case interface for the Authorization service.
 * Called by the REST controller (adapter).
 */
public interface AuthorizationCommandService {

    /**
     * Registers a new user. Persists user + outbox entry in one transaction.
     */
    RegisterResponse register(RegisterRequest request);

    /**
     * Authenticates a user. Returns access token and raw refresh token string.
     * The controller is responsible for setting the refresh token as an HTTP-Only cookie.
     *
     * @return LoginResponse containing the access token; the refresh token is
     *         available via {@link #getLastRefreshToken()} within the same thread
     */
    LoginResponse login(LoginRequest request);

    /**
     * Returns the raw refresh token generated in the last login() call (thread-local).
     * Used by the controller to set the HTTP-Only cookie.
     */
    String getLastRefreshToken();

    /**
     * Logs out the user: deletes refresh token from DB and adds access token JTI to blacklist.
     *
     * @param refreshToken the raw refresh token from the cookie
     * @param accessTokenJti the JTI claim from the current access token
     * @param accessTokenExpiresAt epoch seconds when the access token expires
     */
    void logout(String refreshToken, String accessTokenJti, java.time.ZonedDateTime accessTokenExpiresAt);

    /**
     * Issues a new access token using a valid refresh token.
     */
    RefreshResponse refresh(String refreshToken);
}
