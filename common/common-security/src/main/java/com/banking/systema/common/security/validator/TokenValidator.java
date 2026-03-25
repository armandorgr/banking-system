package com.banking.systema.common.security.validator;

import io.jsonwebtoken.Claims;

public interface TokenValidator {
    Claims parseToken(String token);
}
