package com.banking.system.common.domain.entity;

import com.banking.system.common.domain.valueobject.BaseId;

import java.util.Objects;

/**
 * Base class for all domain entities.
 * Equality is based on identity (ID), not on attribute values.
 *
 * @param <ID> the type of the entity's identifier
 */
public abstract class BaseEntity<ID extends BaseId<?>> {

    private ID id;

    public ID getId() {
        return id;
    }

    public void setId(ID id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity<?> that = (BaseEntity<?>) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
