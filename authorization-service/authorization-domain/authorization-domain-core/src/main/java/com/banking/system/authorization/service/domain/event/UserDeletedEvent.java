package com.banking.system.authorization.service.domain.event;

import com.banking.system.authorization.service.domain.entity.User;
import com.banking.system.common.domain.event.DomainEvent;


import java.time.ZonedDateTime;

/** Raised when a user account is soft-deleted. */
public class UserDeletedEvent implements DomainEvent<User> {
    private final User user;
    private final ZonedDateTime createdAt;

    public UserDeletedEvent(User user, ZonedDateTime createdAt) {
        this.user      = user;
        this.createdAt = createdAt;
    }

    public User getUser() { return user; }

    @Override
    public ZonedDateTime getCreatedAt() { return createdAt; }
}
