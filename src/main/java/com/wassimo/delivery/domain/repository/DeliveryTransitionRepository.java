package com.wassimo.delivery.domain.repository;

import com.wassimo.delivery.domain.enums.DeliveryStatus;

import java.time.OffsetDateTime;

public interface DeliveryTransitionRepository {
    int claim(Long id, Long courierId, OffsetDateTime claimedAt, DeliveryStatus oldStatus, DeliveryStatus newStatus);

    int pickup(Long id, Long courierId, OffsetDateTime pickedUpAt, DeliveryStatus oldStatus, DeliveryStatus newStatus);

    int complete(Long id, Long courierId, OffsetDateTime completedAt, DeliveryStatus oldStatus, DeliveryStatus newStatus);
}
