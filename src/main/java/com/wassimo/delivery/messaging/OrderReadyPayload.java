package com.wassimo.delivery.messaging;

public record OrderReadyPayload(
        Long orderId,
        Long userId,
        Long restaurantId,
        Long branchId,
        String status,
        Long totalCents,
        String currency,
        OrderReadyAddress deliveryAddress
) {
}
