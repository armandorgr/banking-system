package com.banking.system.common.domain.event;

import java.time.ZonedDateTime;

/**
 * Marker interface for all domain events.
 *
 * @param <T> the aggregate type that originated the event
 */
public interface DomainEvent<T> {

    /**
     * Returns the moment the event was created.
     */
    ZonedDateTime getCreatedAt();
}
