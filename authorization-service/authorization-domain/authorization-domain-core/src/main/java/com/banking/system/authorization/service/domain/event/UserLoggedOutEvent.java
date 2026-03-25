package com.banking.system.authorization.service.domain.event;

import com.banking.system.authorization.service.domain.entity.User;
import com.banking.system.common.domain.event.DomainEvent;

import java.time.ZonedDateTime;

/** Raised when a user logs out explicitly. */
public class UserLoggedOutEvent implements DomainEvent<User> {
    private final User user;
    private final ZonedDateTime createdAt;

    public UserLoggedOutEvent(User user, ZonedDateTime createdAt) {
        this.user      = user;
        this.createdAt = createdAt;
    }

    public User getUser() { return user; }

    @Override
    public ZonedDateTime getCreatedAt() { return createdAt; }
}
