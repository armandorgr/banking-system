package com.banking.system.common.dataaccess.adapter;

import com.banking.system.common.dataaccess.repository.GlobalRevokedTokenJpaRepository;
import com.banking.systema.common.security.query.RevokedTokenQueryHelper;

public class RevokedTokenQueryHelperImpl implements RevokedTokenQueryHelper {

    private final GlobalRevokedTokenJpaRepository repository;

    public RevokedTokenQueryHelperImpl(GlobalRevokedTokenJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existsByJti(String jti) {
        return repository.existsByJti(jti);
    }
}
