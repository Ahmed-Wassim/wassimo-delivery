package com.wassimo.delivery.domain.repository;

import com.wassimo.delivery.domain.model.Delivery;
import com.wassimo.delivery.domain.model.Dropoff;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository
public class DeliveryInsertRepositoryImpl implements DeliveryInsertRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public int insertIgnore(Delivery delivery) {
        Dropoff dropoff = delivery.getDropoff();
        return em.createNativeQuery("""
                INSERT INTO deliveries (
                    order_id, user_id, restaurant_id, branch_id,
                    total_cents, currency,
                    dropoff_recipient_name, dropoff_phone, dropoff_line1, dropoff_line2,
                    dropoff_city, dropoff_notes, dropoff_lat, dropoff_lng
                ) VALUES (
                    :orderId, :userId, :restaurantId, :branchId,
                    :totalCents, :currency,
                    :recipientName, :phone, :line1, :line2,
                    :city, :notes, :lat, :lng
                )
                ON CONFLICT (order_id) DO NOTHING
                """)
                .setParameter("orderId", delivery.getOrderId())
                .setParameter("userId", delivery.getUserId())
                .setParameter("restaurantId", delivery.getRestaurantId())
                .setParameter("branchId", delivery.getBranchId())
                .setParameter("totalCents", delivery.getTotalCents())
                .setParameter("currency", delivery.getCurrency())
                .setParameter("recipientName", dropoff.getRecipientName())
                .setParameter("phone", dropoff.getPhone())
                .setParameter("line1", dropoff.getLine1())
                .setParameter("line2", dropoff.getLine2())
                .setParameter("city", dropoff.getCity())
                .setParameter("notes", dropoff.getNotes())
                .setParameter("lat", dropoff.getLat())
                .setParameter("lng", dropoff.getLng())
                .executeUpdate();
    }
}
