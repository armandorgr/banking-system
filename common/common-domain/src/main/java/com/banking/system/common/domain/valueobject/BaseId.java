package com.banking.system.common.domain.valueobject;

import java.util.Objects;

/**
 * Base class for all strongly-typed identifiers in the domain.
 * Wraps a generic value to avoid primitive obsession.
 *
 * @param <T> the underlying ID type (e.g. UUID, Long)
 */
public abstract class BaseId<T> {

    private final T value;

    protected BaseId(T value) {
        this.value = value;
    }

    public T getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseId<?> baseId = (BaseId<?>) o;
        return Objects.equals(value, baseId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
