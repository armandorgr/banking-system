package com.banking.system.authorization.service.application.service;

import com.banking.system.authorization.service.domain.entity.User;

/**
 * Output port for JWT operations.
 * Implemented in authorization-application (JJWT) to keep this module framework-free.
 */
public interface JwtPort {
    String generateAccessToken(User user);
    Long   getAccessTokenExpirationSeconds();
}
