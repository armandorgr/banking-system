package com.banking.system.authorization.service.application.service.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

/** Response payload for POST /register */
@Getter
@Builder
public class RegisterResponse {
    private final UUID userId;
    private final String email;
    private final String firstName;
    private final String lastName;
    private final String role;
    private final String message;
}
