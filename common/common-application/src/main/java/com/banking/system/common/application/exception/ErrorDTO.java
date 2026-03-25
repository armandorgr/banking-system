package com.banking.system.common.application.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.ZonedDateTime;
import java.util.List;

/**
 * Standardized error response returned by all REST controllers.
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorDTO {

    private final String code;
    private final String message;
    private final ZonedDateTime timestamp;
    private final List<String> details;

    public static ErrorDTO of(String code, String message) {
        return ErrorDTO.builder()
                .code(code)
                .message(message)
                .timestamp(ZonedDateTime.now())
                .build();
    }

    public static ErrorDTO of(String code, String message, List<String> details) {
        return ErrorDTO.builder()
                .code(code)
                .message(message)
                .timestamp(ZonedDateTime.now())
                .details(details)
                .build();
    }
}
