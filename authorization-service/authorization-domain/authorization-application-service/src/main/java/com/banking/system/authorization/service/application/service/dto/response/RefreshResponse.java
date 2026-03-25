package com.banking.system.authorization.service.application.service.dto.response;

import lombok.Builder;
import lombok.Getter;

/** Response payload for POST /refresh */
@Getter
@Builder
public class RefreshResponse {
    private final String accessToken;
    private final String tokenType;
    private final Long   expiresIn;
}
