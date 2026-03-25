package com.banking.systema.common.security.query;

public interface RevokedTokenQueryHelper {
    boolean existsByJti(String jti);
}
