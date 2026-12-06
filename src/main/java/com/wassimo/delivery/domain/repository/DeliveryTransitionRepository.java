package com.wassimo.delivery.domain.repository;

import java.time.OffsetDateTime;

public interface DeliveryTransitionRepository {
    int claim(Long id, Long courierId, OffsetDateTime claimedAt);

    int pickup(Long id, Long courierId, OffsetDateTime pickedUpAt);

    int complete(Long id, Long courierId, OffsetDateTime completedAt);
}
