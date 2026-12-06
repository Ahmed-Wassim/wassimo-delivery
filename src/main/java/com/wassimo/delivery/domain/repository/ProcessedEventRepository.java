package com.wassimo.delivery.domain.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class ProcessedEventRepository {

    @PersistenceContext
    private EntityManager em;

    public int insertIgnore(UUID eventId, String eventType) {
        return em.createNativeQuery("""
                INSERT INTO delivery_processed_events(event_id, event_type, processed_at)
                VALUES (:eventId, :eventType, NOW())
                ON CONFLICT (event_id) DO NOTHING
                """)
                .setParameter("eventId", eventId)
                .setParameter("eventType", eventType)
                .executeUpdate();
    }
}
