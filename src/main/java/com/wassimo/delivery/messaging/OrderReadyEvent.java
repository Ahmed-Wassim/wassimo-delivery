package com.wassimo.delivery.messaging;

public record OrderReadyEvent(
        String eventId,
        String eventType,
        OrderReadyPayload payload
) {
}
