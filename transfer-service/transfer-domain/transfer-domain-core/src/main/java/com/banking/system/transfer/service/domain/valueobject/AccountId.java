package com.banking.system.transfer.service.domain.valueobject;

import com.banking.system.common.domain.valueobject.BaseId;

import java.util.UUID;

public class AccountId extends BaseId<UUID> {
    public AccountId(UUID value) {
        super(value);
    }

    public static AccountId of(UUID value) {
        return new AccountId(value);
    }

    @Override
    public String toString() {
        return "AccountId{" + this.getValue() + "}";
    }
}
