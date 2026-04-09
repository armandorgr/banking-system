package com.banking.system.authorization.service.domain.entity;

import com.banking.system.authorization.service.domain.event.*;
import com.banking.system.authorization.service.domain.event.UserCreatedEvent;
import com.banking.system.authorization.service.domain.event.UserDeletedEvent;
import com.banking.system.authorization.service.domain.event.UserLoggedInEvent;
import com.banking.system.authorization.service.domain.event.UserLoggedOutEvent;
import com.banking.system.authorization.service.domain.exception.AuthorizationDomainException;
import com.banking.system.authorization.service.domain.valueobject.AccountId;
import com.banking.system.authorization.service.domain.valueobject.Email;
import com.banking.system.authorization.service.domain.valueobject.EncryptedPassword;
import com.banking.system.authorization.service.domain.valueobject.UserRole;
import com.banking.system.common.domain.entity.AggregateRoot;
import com.banking.system.common.domain.valueobject.UserId;

import java.time.ZonedDateTime;

/**
 * User Aggregate Root.
 * Encapsulates all business rules related to user lifecycle.
 * No Spring/JPA annotations — pure domain object.
 */
public class User extends AggregateRoot<UserId> {

    private final Email email;
    private final EncryptedPassword password;
    private final String firstName;
    private final String lastName;
    private final UserRole role;
    private boolean enabled;
    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;
    private AccountId accountId;

    private User(Builder builder) {
        super.setId(builder.id);
        email = builder.email;
        password = builder.password;
        firstName = builder.firstName;
        lastName = builder.lastName;
        role = builder.role;
        enabled = builder.enabled;
        createdAt = builder.createdAt;
        updatedAt = builder.updatedAt;
        accountId = builder.accountId;
    }

    public Email getEmail() {
        return email;
    }

    public EncryptedPassword getPassword() {
        return password;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }

    public ZonedDateTime getUpdatedAt() {
        return updatedAt;
    }

    public AccountId getAccountId() {
        return accountId;
    }

    /**
     * Validates and initialises a brand-new user.
     * Raises a {@link UserCreatedEvent}.
     */
    public void initializeUser() {
        validateUser();
        this.enabled = true;
        this.createdAt = ZonedDateTime.now();
        this.updatedAt = ZonedDateTime.now();
        addDomainEvent(new UserCreatedEvent(this, createdAt));
    }

    /**
     * Records a successful login attempt.
     * Raises a {@link UserLoggedInEvent}.
     */
    public void recordLogin() {
        if (!enabled) {
            throw new AuthorizationDomainException(
                    "User account is disabled: " + email.getValue());
        }
        addDomainEvent(new UserLoggedInEvent(this, ZonedDateTime.now()));
    }

    /**
     * Records a logout.
     * Raises a {@link UserLoggedOutEvent}.
     */
    public void recordLogout() {
        addDomainEvent(new UserLoggedOutEvent(this, ZonedDateTime.now()));
    }

    /**
     * Soft-deletes this user.
     * Raises a {@link UserDeletedEvent}.
     */
    public void delete() {
        this.enabled = false;
        this.updatedAt = ZonedDateTime.now();
        addDomainEvent(new UserDeletedEvent(this, updatedAt));
    }

    public void associateAccount(AccountId accountId){
        this.accountId = accountId;
        this.updatedAt = ZonedDateTime.now();
    }

    private void validateUser() {
        if (email == null) {
            throw new AuthorizationDomainException("User email is required");
        }
        if (password == null) {
            throw new AuthorizationDomainException("User password is required");
        }
        if (firstName == null || firstName.isBlank()) {
            throw new AuthorizationDomainException("User first name is required");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new AuthorizationDomainException("User last name is required");
        }
    }

    public static final class Builder {
        private UserId id;
        private Email email;
        private EncryptedPassword password;
        private String firstName;
        private String lastName;
        private UserRole role;
        private boolean enabled;
        private ZonedDateTime createdAt;
        private ZonedDateTime updatedAt;
        private AccountId accountId;

        private Builder() {
        }

        public static Builder builder() {
            return new Builder();
        }

        public Builder id(UserId val) {
            id = val;
            return this;
        }

        public Builder email(Email val) {
            email = val;
            return this;
        }

        public Builder password(EncryptedPassword val) {
            password = val;
            return this;
        }

        public Builder firstName(String val) {
            firstName = val;
            return this;
        }

        public Builder lastName(String val) {
            lastName = val;
            return this;
        }

        public Builder role(UserRole val) {
            role = val;
            return this;
        }

        public Builder enabled(boolean val) {
            enabled = val;
            return this;
        }

        public Builder createdAt(ZonedDateTime val) {
            createdAt = val;
            return this;
        }

        public Builder updatedAt(ZonedDateTime val) {
            updatedAt = val;
            return this;
        }

        public Builder accountId(AccountId val) {
            accountId = val;
            return this;
        }

        public User build() {
            return new User(this);
        }
    }
}
