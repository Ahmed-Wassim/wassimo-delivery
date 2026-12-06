package com.wassimo.delivery.domain.repository;

import com.wassimo.delivery.domain.model.DeliveryOutbox;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DeliveryOutboxRepository extends JpaRepository<DeliveryOutbox, Long> {

    @Query(value = """
            SELECT * FROM delivery_outbox
            WHERE status = 'pending' AND next_retry_at <= NOW()
            ORDER BY created_at
            LIMIT 20
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<DeliveryOutbox> findPendingForPublish();
}
