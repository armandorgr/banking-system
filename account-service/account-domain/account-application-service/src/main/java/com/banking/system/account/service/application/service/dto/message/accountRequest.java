package com.banking.system.account.service.application.service.dto.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class accountRequest {
    private final String id;
    private final String firstName;
    private final String lastname;
    private final String email;
    private final String sagaId;
}
