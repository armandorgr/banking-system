package com.banking.system.authorization.service.application.service.dto.response;

import lombok.Builder;
import lombok.Getter;

/** Response payload for POST /login — access token in body, refresh token via HTTP-Only cookie */
@Getter
@Builder
public class LoginResponse {
    private final String accessToken;
    private final String tokenType;
    private final Long   expiresIn;   // seconds
    private final String email;
    private final String role;
}
