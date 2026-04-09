package com.banking.system.authorization.service.application.service;

import com.banking.system.authorization.service.application.service.dto.request.LoginRequest;
import com.banking.system.authorization.service.application.service.dto.request.RegisterRequest;
import com.banking.system.authorization.service.application.service.dto.response.LoginResponse;
import com.banking.system.authorization.service.application.service.dto.response.RefreshResponse;
import com.banking.system.authorization.service.application.service.dto.response.RegisterResponse;
import com.banking.system.authorization.service.application.service.helper.AuthorizationOutboxHelper;
import com.banking.system.authorization.service.application.service.mapper.AuthorizationDomainMapper;
import com.banking.system.authorization.service.application.service.port.input.service.AuthorizationCommandService;
import com.banking.system.authorization.service.application.service.port.output.repository.RefreshTokenRepository;
import com.banking.system.authorization.service.application.service.port.output.repository.RevokedTokenRepository;
import com.banking.system.authorization.service.application.service.port.output.repository.UserRepository;
import com.banking.system.authorization.service.domain.entity.RefreshToken;
import com.banking.system.authorization.service.domain.entity.RevokedToken;
import com.banking.system.authorization.service.domain.entity.User;
import com.banking.system.authorization.service.domain.event.UserCreatedEvent;
import com.banking.system.authorization.service.domain.exception.AuthorizationDomainException;
import com.banking.system.authorization.service.domain.exception.AuthorizationNotFoundException;
import com.banking.system.authorization.service.domain.service.AuthorizationDomainService;
import com.banking.system.authorization.service.domain.valueobject.Email;
import com.banking.system.authorization.service.domain.valueobject.TokenId;
import com.banking.system.outbox.model.OutboxStatus;
import com.banking.system.saga.SagaStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Implementation of the AuthorizationCommandService input port.
 * Orchestrates domain service, repositories, and outbox helper.
 * <p>
 * NOTE: JWT generation/validation is delegated to JwtService (in authorization-application module)
 * via a port interface to keep this layer framework-agnostic regarding security libraries.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorizationCommandServiceImpl implements AuthorizationCommandService {

    private final AuthorizationDomainService domainService;
    private final AuthorizationDomainMapper domainMapper;
    private final AuthorizationOutboxHelper outboxHelper;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RevokedTokenRepository revokedTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtPort jwtPort;
    private final RefreshTokenPort refreshTokenPort;

    // Thread-local to pass the raw refresh token back to the controller
    private final ThreadLocal<String> lastRefreshToken = new ThreadLocal<>();

    // ── Register ─────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        Email email = Email.of(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new AuthorizationDomainException(
                    "A user with email '" + email.getValue() + "' already exists");
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());
        User user = domainMapper.registerRequestToUser(request, hashedPassword);

        // Domain service validates invariants and raises UserCreatedEvent
        UserCreatedEvent event = domainService.validateAndInitiateUserRegistration(user);
        // Persist user and outbox entry in the SAME transaction (Outbox Pattern)
        User savedUser = userRepository.save(user);
        log.info("Event userid: {}, saved user id: {}, user userid: {}", event.getUser().getId().getValue(), savedUser.getId().getValue(), user.getId().getValue());
        outboxHelper.saveUserCreatedOutboxMessage(
                domainMapper.userCreatedEventToPayload(event),
                SagaStatus.STARTED,
                OutboxStatus.STARTED,
                UUID.randomUUID()
        );

        log.info("User registered: id='{}' email='{}'",
                savedUser.getId().getValue(), savedUser.getEmail().getValue());

        return domainMapper.userToRegisterResponse(savedUser);
    }

    // ── Login ────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        Email email = Email.of(request.getEmail());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthorizationNotFoundException(
                        "Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword().getValue())) {
            throw new AuthorizationDomainException("Invalid credentials");
        }

        user.recordLogin();

        // Delete any existing refresh token for this user (single session per user)
        refreshTokenRepository.deleteByUserId(user.getId());

        // Generate tokens
        String accessToken = jwtPort.generateAccessToken(user);
        String rawRefreshToken = refreshTokenPort.generateRawToken();

        // Persist new refresh token
        RefreshToken refreshToken = RefreshToken.Builder.builder()
                .id(TokenId.of(UUID.randomUUID()))
                .token(rawRefreshToken)
                .userId(user.getId())
                .expiryDate(ZonedDateTime.now().plusDays(7))
                .createdAt(ZonedDateTime.now())
                .build();
        refreshTokenRepository.save(refreshToken);

        // Store raw token for the controller to set as cookie
        lastRefreshToken.set(rawRefreshToken);

        log.info("User logged in: id='{}' email='{}'",
                user.getId().getValue(), user.getEmail().getValue());

        return domainMapper.toLoginResponse(user, accessToken,
                jwtPort.getAccessTokenExpirationSeconds());
    }

    @Override
    public String getLastRefreshToken() {
        String token = lastRefreshToken.get();
        lastRefreshToken.remove();
        return token;
    }

    // ── Logout ───────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void logout(String refreshToken, String accessTokenJti,
                       ZonedDateTime accessTokenExpiresAt) {

        // Find and delete the refresh token
        refreshTokenRepository.findByToken(refreshToken)
                .ifPresent(rt -> {
                    User user = userRepository.findById(rt.getUserId())
                            .orElseThrow(() -> new AuthorizationNotFoundException(
                                    "User not found for refresh token"));
                    user.recordLogout();

                    // Revoke access token by JTI (blacklist)
                    RevokedToken revokedToken = domainService.createRevokedToken(
                            accessTokenJti, user, accessTokenExpiresAt);
                    revokedTokenRepository.save(revokedToken);

                    refreshTokenRepository.deleteByToken(refreshToken);

                    log.info("User logged out: userId='{}' jti='{}'",
                            user.getId().getValue(), accessTokenJti);
                });
    }

    // ── Refresh ──────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public RefreshResponse refresh(String rawRefreshToken) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(rawRefreshToken)
                .orElseThrow(() -> new AuthorizationDomainException(
                        "Refresh token not found or already revoked"));

        domainService.validateRefreshToken(refreshToken);

        User user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new AuthorizationNotFoundException(
                        "User not found for refresh token"));

        String newAccessToken = jwtPort.generateAccessToken(user);

        log.info("Token refreshed for userId='{}'", user.getId().getValue());

        return domainMapper.toRefreshResponse(newAccessToken,
                jwtPort.getAccessTokenExpirationSeconds());
    }
}
