package com.banking.system.common.domain.entity;

import com.banking.system.common.domain.event.DomainEvent;
import com.banking.system.common.domain.valueobject.BaseId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Marker base class for Aggregate Roots.
 * Aggregate roots accumulate domain events that are dispatched after persistence.
 *
 * @param <ID> the type of the aggregate's identifier
 */
public abstract class AggregateRoot<ID extends BaseId<?>> extends BaseEntity<ID> {

    private final List<DomainEvent<?>> domainEvents = new ArrayList<>();

    protected void addDomainEvent(DomainEvent<?> event) {
        domainEvents.add(event);
    }

    public List<DomainEvent<?>> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }
}
