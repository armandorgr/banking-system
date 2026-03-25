package com.banking.system.authorization.service.application.service.mapper;

import com.banking.system.authorization.service.application.service.dto.request.RegisterRequest;
import com.banking.system.authorization.service.application.service.dto.response.LoginResponse;
import com.banking.system.authorization.service.application.service.dto.response.RefreshResponse;
import com.banking.system.authorization.service.application.service.dto.response.RegisterResponse;
import com.banking.system.authorization.service.application.service.outbox.model.AuthorizationCreatedEventPayload;
import com.banking.system.authorization.service.domain.entity.User;
import com.banking.system.authorization.service.domain.event.UserCreatedEvent;
import com.banking.system.authorization.service.domain.valueobject.Email;
import com.banking.system.authorization.service.domain.valueobject.EncryptedPassword;
import com.banking.system.authorization.service.domain.valueobject.UserRole;
import com.banking.system.common.domain.valueobject.UserId;
import org.mapstruct.Mapper;

import java.util.UUID;

/**
 * MapStruct mapper between domain objects, DTOs and outbox payloads.
 * Spring component — instantiated by the MapStruct annotation processor.
 */
@Mapper(componentModel = "spring")
public interface AuthorizationDomainMapper {

    /**
     * Converts a RegisterRequest into a new (uninitialised) User aggregate.
     * ID and password hashing are set by the application service before calling initializeUser().
     */
    default User registerRequestToUser(RegisterRequest request, String hashedPassword) {
        return User.Builder.builder()
                .id(UserId.of(UUID.randomUUID()))
                .email(Email.of(request.getEmail()))
                .password(EncryptedPassword.of(hashedPassword))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(UserRole.USER)
                .enabled(false)     // initializeUser() sets this to true
                .build();
    }

    default RegisterResponse userToRegisterResponse(User user) {
        return RegisterResponse.builder()
                .userId(user.getId().getValue())
                .email(user.getEmail().getValue())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .message("User registered successfully. Account is pending activation.")
                .build();
    }

    default LoginResponse toLoginResponse(User user, String accessToken, Long expiresIn) {
        return LoginResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .email(user.getEmail().getValue())
                .role(user.getRole().name())
                .build();
    }

    default RefreshResponse toRefreshResponse(String newAccessToken, Long expiresIn) {
        return RefreshResponse.builder()
                .accessToken(newAccessToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .build();
    }

    default AuthorizationCreatedEventPayload userCreatedEventToPayload(UserCreatedEvent event) {
        User user = event.getUser();
        return AuthorizationCreatedEventPayload.builder()
                .userId(user.getId().getValue().toString())
                .email(user.getEmail().getValue())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .createdAt(event.getCreatedAt())
                .build();
    }
}
