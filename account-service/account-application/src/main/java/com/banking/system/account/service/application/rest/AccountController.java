package com.banking.system.account.service.application.rest;

import com.banking.system.account.service.application.service.dto.response.AccountResponse;
import com.banking.system.account.service.application.service.port.input.service.AccountCommandService;
import com.banking.system.account.service.application.service.port.input.service.AccountQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountCommandService accountCommandService;
    private final AccountQueryService accountQueryService;

    @GetMapping("/me")
    public ResponseEntity<AccountResponse> getMyAccount(Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        log.info("Received get my account request for userId: {}", userId);
        AccountResponse response = accountQueryService.getAccountByUserId(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable("accountId") UUID accountId) {
        log.info("Received get account request for accountId: {}", accountId);
        AccountResponse response = accountQueryService.getAccountById(accountId);
        return ResponseEntity.ok(response);
    }
}
