package com.banking.system.authorization.service.application.service.outbox.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

/**
 * JSON payload written to the outbox table for a UserCreated event.
 * Serialized to String; deserialized by the messaging adapter before publishing.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthorizationCreatedEventPayload {

    @JsonProperty("userId")
    private String userId;

    @JsonProperty("email")
    private String email;

    @JsonProperty("firstName")
    private String firstName;

    @JsonProperty("lastName")
    private String lastName;

    @JsonProperty("role")
    private String role;

    @JsonProperty("createdAt")
    private ZonedDateTime createdAt;
}
