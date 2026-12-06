package com.wassimo.delivery.messaging;

public record OrderReadyAddress(
        String recipientName,
        String phone,
        String line1,
        String line2,
        String city,
        String notes,
        Double lat,
        Double lng
) {
}
