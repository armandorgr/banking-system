package com.banking.system.outbox.model;

/**
 * Lifecycle states of an outbox message.
 *
 * <ul>
 *   <li>STARTED   – persisted, pending Kafka publication</li>
 *   <li>COMPLETED – successfully published to Kafka</li>
 *   <li>FAILED    – publication failed after retries</li>
 * </ul>
 */
public enum OutboxStatus {
    STARTED,
    COMPLETED,
    FAILED
}
