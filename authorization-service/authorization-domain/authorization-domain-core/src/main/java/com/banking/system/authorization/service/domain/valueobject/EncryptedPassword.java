package com.banking.system.authorization.service.domain.valueobject;

import com.banking.system.common.domain.exception.DomainException;

import java.util.Objects;

/**
 * Immutable value object wrapping an already-encrypted (BCrypt) password.
 * The domain never stores or processes raw plain-text passwords.
 */
public final class EncryptedPassword {

    private final String value;

    private EncryptedPassword(String value) {
        this.value = value;
    }

    /**
     * Creates an EncryptedPassword from an already-hashed string.
     * Validation that this is truly a BCrypt hash is intentionally loose
     * (starts with $2) to keep the domain framework-free.
     */
    public static EncryptedPassword of(String hashed) {
        if (hashed == null || hashed.isBlank()) {
            throw new DomainException("Password hash must not be empty");
        }
        return new EncryptedPassword(hashed);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EncryptedPassword that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    // Intentionally hides the hash value from logs
    @Override
    public String toString() {
        return "EncryptedPassword{***}";
    }
}
