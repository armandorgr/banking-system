package com.banking.system.authorization.service.application.service;

/**
 * Output port for generating cryptographically secure refresh token strings.
 * Implemented in authorization-application.
 */
public interface RefreshTokenPort {
    String generateRawToken();
}
