package com.wassimo.delivery.domain.repository;

import com.wassimo.delivery.domain.enums.DeliveryStatus;

import java.time.OffsetDateTime;

public interface DeliveryClaimRepository {
    int claim(Long id, Long courierId, OffsetDateTime claimedAt, DeliveryStatus oldStatus, DeliveryStatus newStatus);
}
