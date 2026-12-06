package com.wassimo.delivery.domain.repository;

import com.wassimo.delivery.domain.model.DeliveryOutbox;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryOutboxRepository extends JpaRepository<DeliveryOutbox, Long> {
}
