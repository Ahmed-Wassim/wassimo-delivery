package com.wassimo.delivery.domain.repository;

import com.wassimo.delivery.domain.enums.DeliveryStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;

@Repository
public class DeliveryTransitionRepositoryImpl implements DeliveryTransitionRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public int claim(Long id, Long courierId, OffsetDateTime claimedAt) {
        int updated = em.createQuery("""
                UPDATE Delivery d
                SET d.status = :newStatus, d.courierId = :courierId, d.claimedAt = :claimedAt
                WHERE d.id = :id AND d.status = :oldStatus
                """)
                .setParameter("id", id)
                .setParameter("courierId", courierId)
                .setParameter("claimedAt", claimedAt)
                .setParameter("oldStatus", DeliveryStatus.CREATED)
                .setParameter("newStatus", DeliveryStatus.CLAIMED)
                .executeUpdate();
        em.clear();
        return updated;
    }

    @Override
    public int pickup(Long id, Long courierId, OffsetDateTime pickedUpAt) {
        int updated = em.createQuery("""
                UPDATE Delivery d
                SET d.status = :newStatus, d.pickedUpAt = :pickedUpAt
                WHERE d.id = :id AND d.courierId = :courierId AND d.status = :oldStatus
                """)
                .setParameter("id", id)
                .setParameter("courierId", courierId)
                .setParameter("pickedUpAt", pickedUpAt)
                .setParameter("oldStatus", DeliveryStatus.CLAIMED)
                .setParameter("newStatus", DeliveryStatus.PICKED_UP)
                .executeUpdate();
        em.clear();
        return updated;
    }

    @Override
    public int complete(Long id, Long courierId, OffsetDateTime completedAt) {
        int updated = em.createQuery("""
                UPDATE Delivery d
                SET d.status = :newStatus, d.completedAt = :completedAt
                WHERE d.id = :id AND d.courierId = :courierId AND d.status = :oldStatus
                """)
                .setParameter("id", id)
                .setParameter("courierId", courierId)
                .setParameter("completedAt", completedAt)
                .setParameter("oldStatus", DeliveryStatus.PICKED_UP)
                .setParameter("newStatus", DeliveryStatus.COMPLETED)
                .executeUpdate();
        em.clear();
        return updated;
    }
}
