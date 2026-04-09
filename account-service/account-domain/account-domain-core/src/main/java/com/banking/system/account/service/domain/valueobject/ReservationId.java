package com.banking.system.account.service.domain.valueobject;

import com.banking.system.common.domain.valueobject.BaseId;

import java.util.UUID;

public class ReservationId extends BaseId<UUID> {

    public ReservationId(UUID value) {
        super(value);
    }

    public static ReservationId of(UUID value) {
        return new ReservationId(value);
    }

    @Override
    public String toString() {
        return "ReservationId{" + getValue() + "}";
    }
}
