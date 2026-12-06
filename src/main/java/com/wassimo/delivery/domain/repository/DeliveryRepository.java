package com.wassimo.delivery.domain.repository;

import com.wassimo.delivery.domain.model.Delivery;
import com.wassimo.delivery.domain.enums.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long>, DeliveryTransitionRepository {
    Optional<Delivery> findByOrderId(Long orderId);

    boolean existsByOrderId(Long orderId);

    List<Delivery> findByStatusOrderByCreatedAtAsc(DeliveryStatus status);
}
