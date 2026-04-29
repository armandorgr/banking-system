package com.banking.system.transfer.service.messaging.mapper;

import com.banking.system.kafka.avro.model.BalanceConfirmationRequestAvroModel;
import com.banking.system.kafka.avro.model.BalanceConfirmationResponseAvroModel;
import com.banking.system.kafka.avro.model.BalanceReservationRequestAvroModel;
import com.banking.system.kafka.avro.model.BalanceReservationResponseAvroModel;
import com.banking.system.transfer.service.application.service.dto.message.BalanceConfirmationResponse;
import com.banking.system.transfer.service.application.service.dto.message.BalanceConfirmationStatus;
import com.banking.system.transfer.service.application.service.dto.message.BalanceReservationResponse;
import com.banking.system.transfer.service.application.service.dto.message.BalanceReservationStatus;
import com.banking.system.transfer.service.application.service.outbox.model.BalanceConfirmationRequestPayload;
import com.banking.system.transfer.service.application.service.outbox.model.BalanceReservationRequestPayload;
import org.springframework.stereotype.Component;

@Component
public class TransferMessagingMapper {

    public BalanceReservationRequestAvroModel reservationPayloadToAvro(String sagaId,
                                                                       BalanceReservationRequestPayload payload) {
        return BalanceReservationRequestAvroModel.newBuilder()
                .setSagaId(sagaId)
                .setTransferId(payload.getTransferId())
                .setFromAccountId(payload.getFromAccountId())
                .setToAccountId(payload.getToAccountId())
                .setAmount(payload.getAmount())
                .setCreatedAt(payload.getCreatedAt().toInstant())
                .build();
    }

    public BalanceConfirmationRequestAvroModel confirmationPayloadToAvro(String sagaId,
                                                                         BalanceConfirmationRequestPayload payload) {
        return BalanceConfirmationRequestAvroModel.newBuilder()
                .setSagaId(sagaId)
                .setTransferId(payload.getTransferId())
                .setAccountId(payload.getAccountId())
                .setReservationId(payload.getReservationId())
                .setCreatedAt(payload.getCreatedAt().toInstant())
                .build();
    }

    public BalanceReservationResponse avroToReservationResponse(BalanceReservationResponseAvroModel avro) {
        return BalanceReservationResponse.builder()
                .sagaId(avro.getSagaId())
                .transferId(avro.getTransferId())
                .reservationId(avro.getReservationId())
                .accountId(avro.getAccountId())
                .amount(avro.getAmount())
                .status(BalanceReservationStatus.valueOf(avro.getStatus().name()))
                .reason(avro.getReason())
                .createdAt(avro.getCreatedAt())
                .build();
    }

    public BalanceConfirmationResponse avroToConfirmationResponse(BalanceConfirmationResponseAvroModel avro) {
        return BalanceConfirmationResponse.builder()
                .sagaId(avro.getSagaId())
                .transferId(avro.getTransferId())
                .accountId(avro.getAccountId())
                .reservationId(avro.getReservationId())
                .status(BalanceConfirmationStatus.valueOf(avro.getStatus().name()))
                .reason(avro.getReason())
                .createdAt(avro.getCreatedAt())
                .build();
    }
}
