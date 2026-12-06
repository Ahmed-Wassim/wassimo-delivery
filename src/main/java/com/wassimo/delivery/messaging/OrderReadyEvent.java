package com.wassimo.delivery.messaging;

public record OrderReadyEvent(
        String eventId,
        String eventType,
        String version,
        String occurredAt,
        String correlationId,
        String producer,
        OrderReadyPayload payload
) {
}
