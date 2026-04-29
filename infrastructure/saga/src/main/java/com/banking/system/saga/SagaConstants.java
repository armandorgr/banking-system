package com.banking.system.saga;

/**
 * Shared SAGA name constants to avoid magic strings across modules.
 */
public final class SagaConstants {

    public static final String AUTHORIZATION_SAGA_NAME = "AuthorizationSaga";
    public static final String TRANSFER_SAGA_NAME = "TransferSaga";

    // ── Transfer saga step types (used as outbox `type` discriminator) ────────
    public static final String BALANCE_RESERVATION_REQUEST = "BALANCE_RESERVATION_REQUEST";
    public static final String BALANCE_RESERVATION_RESPONSE = "BALANCE_RESERVATION_RESPONSE";
    public static final String BALANCE_CONFIRMATION_REQUEST = "BALANCE_CONFIRMATION_REQUEST";
    public static final String BALANCE_CONFIRMATION_RESPONSE = "BALANCE_CONFIRMATION_RESPONSE";

    private SagaConstants() {}
}
