package com.banking.system.common.domain.valueobject;

import java.util.UUID;

/**
 * Strongly-typed identifier for User aggregates.
 */
public class UserId extends BaseId<UUID> {

    public UserId(UUID value) {
        super(value);
    }

    public static UserId of(UUID value) {
        return new UserId(value);
    }

    @Override
    public String toString() {
        return "UserId{" + getValue() + "}";
    }
}
