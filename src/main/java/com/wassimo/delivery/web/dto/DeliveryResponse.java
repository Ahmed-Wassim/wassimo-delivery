package com.wassimo.delivery.web.dto;

import com.wassimo.delivery.domain.model.Delivery;
import com.wassimo.delivery.domain.model.Dropoff;

import java.time.OffsetDateTime;
import java.util.Locale;

public record DeliveryResponse(
        Long id,
        Long orderId,
        Long userId,
        Long restaurantId,
        Long branchId,
        Long courierId,
        String status,
        DropoffResponse dropoff,
        Long totalCents,
        String currency,
        OffsetDateTime createdAt,
        OffsetDateTime claimedAt,
        OffsetDateTime pickedUpAt,
        OffsetDateTime completedAt
) {
    public static DeliveryResponse from(Delivery d) {
        Dropoff drop = d.getDropoff();
        return new DeliveryResponse(
                d.getId(),
                d.getOrderId(),
                d.getUserId(),
                d.getRestaurantId(),
                d.getBranchId(),
                d.getCourierId(),
                d.getStatus().name().toLowerCase(Locale.ROOT),
                new DropoffResponse(drop.getRecipientName(), drop.getPhone(), drop.getLine1(), drop.getLine2(), drop.getCity(), drop.getNotes(), drop.getLat(), drop.getLng()),
                d.getTotalCents(),
                d.getCurrency(),
                d.getCreatedAt(),
                d.getClaimedAt(),
                d.getPickedUpAt(),
                d.getCompletedAt()
        );
    }

    public record DropoffResponse(String recipientName, String phone, String line1, String line2, String city, String notes, Double lat, Double lng) {}
}
