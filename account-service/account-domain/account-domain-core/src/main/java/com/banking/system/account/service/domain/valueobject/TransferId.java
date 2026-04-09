package com.banking.system.account.service.domain.valueobject;

import com.banking.system.common.domain.valueobject.BaseId;

import java.util.UUID;

public class TransferId extends BaseId<UUID> {

    public TransferId(UUID value) {
        super(value);
    }

    public static TransferId of(UUID value) {
        return new TransferId(value);
    }

    @Override
    public String toString() {
        return "TransferId{" + getValue() + "}";
    }
}
