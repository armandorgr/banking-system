package com.banking.system.transfer.service.application.rest;

import com.banking.system.transfer.service.application.service.dto.request.TransferRequest;
import com.banking.system.transfer.service.application.service.dto.response.TransferResponse;
import com.banking.system.transfer.service.application.service.port.input.service.TransferCommandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/transfers")
public class TransferController {
    private final TransferCommandService commandService;

    @PostMapping
    public ResponseEntity<TransferResponse> createTransfer(@Valid @RequestBody TransferRequest request) {
        TransferResponse response = commandService.createTransfer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
