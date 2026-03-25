package com.banking.system.authorization.service.domain.service;

import com.banking.system.authorization.service.domain.entity.RefreshToken;
import com.banking.system.authorization.service.domain.entity.RevokedToken;
import com.banking.system.authorization.service.domain.entity.User;
import com.banking.system.authorization.service.domain.event.UserCreatedEvent;
import com.banking.system.authorization.service.domain.exception.AuthorizationDomainException;
import com.banking.system.authorization.service.domain.valueobject.Email;
import com.banking.system.authorization.service.domain.valueobject.EncryptedPassword;
import com.banking.system.authorization.service.domain.valueobject.TokenId;
import com.banking.system.authorization.service.domain.valueobject.UserRole;
import com.banking.system.common.domain.valueobject.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AuthorizationDomainService Tests")
class AuthorizationDomainServiceTest {

    private AuthorizationDomainService domainService;

    @BeforeEach
    void setUp() {
        domainService = new AuthorizationDomainServiceImpl();
    }

    // ── Register ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should raise UserCreatedEvent when user is valid")
    void shouldRaiseUserCreatedEvent() {
        User user = buildValidUser();

        UserCreatedEvent event = domainService.validateAndInitiateUserRegistration(user);

        assertNotNull(event);
        assertEquals(user.getEmail().getValue(), event.getUser().getEmail().getValue());
        assertTrue(user.isEnabled());
        assertNotNull(user.getCreatedAt());
    }

    @Test
    @DisplayName("Should throw when email is null")
    void shouldThrowWhenEmailIsNull() {
        User user = User.Builder.builder()
                .id(UserId.of(UUID.randomUUID()))
                .password(EncryptedPassword.of("$2a$12$hashedpassword"))
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.USER)
                .enabled(false)
                .build();

        assertThrows(AuthorizationDomainException.class,
                () -> domainService.validateAndInitiateUserRegistration(user));
    }

    // ── Refresh Token ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should pass validation for a non-expired refresh token")
    void shouldPassValidationForValidRefreshToken() {
        RefreshToken token = buildRefreshToken(ZonedDateTime.now().plusDays(1));

        assertDoesNotThrow(() -> domainService.validateRefreshToken(token));
    }

    @Test
    @DisplayName("Should throw when refresh token is expired")
    void shouldThrowWhenRefreshTokenExpired() {
        RefreshToken token = buildRefreshToken(ZonedDateTime.now().minusDays(1));

        assertThrows(AuthorizationDomainException.class,
                () -> domainService.validateRefreshToken(token));
    }

    @Test
    @DisplayName("Should throw when refresh token is null")
    void shouldThrowWhenRefreshTokenIsNull() {
        assertThrows(AuthorizationDomainException.class,
                () -> domainService.validateRefreshToken(null));
    }

    // ── Revoked Token ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should create a valid RevokedToken")
    void shouldCreateRevokedToken() {
        User user  = buildValidUser();
        domainService.validateAndInitiateUserRegistration(user);
        String jti = UUID.randomUUID().toString();
        ZonedDateTime exp = ZonedDateTime.now().plusMinutes(15);

        RevokedToken revoked = domainService.createRevokedToken(jti, user, exp);

        assertNotNull(revoked);
        assertEquals(jti, revoked.getJti());
        assertEquals(user.getId(), revoked.getUserId());
    }

    @Test
    @DisplayName("Should throw when JTI is blank")
    void shouldThrowWhenJtiIsBlank() {
        User user = buildValidUser();
        domainService.validateAndInitiateUserRegistration(user);

        assertThrows(AuthorizationDomainException.class,
                () -> domainService.createRevokedToken("", user, ZonedDateTime.now().plusMinutes(15)));
    }

    // ── Value objects ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Email.of should normalize to lowercase")
    void emailShouldNormalizeLowercase() {
        Email email = Email.of("User@Example.COM");
        assertEquals("user@example.com", email.getValue());
    }

    @Test
    @DisplayName("Email.of should throw on invalid format")
    void emailShouldThrowOnInvalidFormat() {
        assertThrows(AuthorizationDomainException.class, () -> Email.of("not-an-email"));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private User buildValidUser() {
        return User.Builder.builder()
                .id(UserId.of(UUID.randomUUID()))
                .email(Email.of("john.doe@example.com"))
                .password(EncryptedPassword.of("$2a$12$hashedpassword"))
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.USER)
                .enabled(false)
                .build();
    }

    private RefreshToken buildRefreshToken(ZonedDateTime expiry) {
        return RefreshToken.Builder.builder()
                .id(TokenId.of(UUID.randomUUID()))
                .token("raw-token-value")
                .userId(UserId.of(UUID.randomUUID()))
                .expiryDate(expiry)
                .createdAt(ZonedDateTime.now())
                .build();
    }
}
