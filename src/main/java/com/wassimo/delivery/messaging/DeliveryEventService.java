package com.wassimo.delivery.messaging;

import com.wassimo.delivery.domain.model.Delivery;
import com.wassimo.delivery.domain.repository.DeliveryRepository;
import com.wassimo.delivery.domain.enums.DeliveryStatus;
import com.wassimo.delivery.domain.model.Dropoff;
import com.wassimo.delivery.domain.repository.ProcessedEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class DeliveryEventService {

    private final ProcessedEventRepository processedEvents;
    private final DeliveryRepository deliveries;

    public DeliveryEventService(ProcessedEventRepository processedEvents, DeliveryRepository deliveries) {
        this.processedEvents = processedEvents;
        this.deliveries = deliveries;
    }

    @Transactional
    public void handleOrderReady(OrderReadyEvent event) {
        if (processedEvents.insertIgnore(UUID.fromString(event.eventId()), event.eventType()) == 0) {
            return;
        }
        if (deliveries.existsByOrderId(event.payload().orderId())) {
            return;
        }
        deliveries.save(toDelivery(event.payload()));
    }

    private Delivery toDelivery(OrderReadyPayload payload) {
        if (payload.deliveryAddress() == null) {
            throw new IllegalArgumentException("missing delivery_address");
        }

        Delivery delivery = new Delivery();
        delivery.setOrderId(payload.orderId());
        delivery.setUserId(payload.userId());
        delivery.setRestaurantId(payload.restaurantId());
        delivery.setBranchId(payload.branchId());
        delivery.setStatus(DeliveryStatus.CREATED);
        delivery.setTotalCents(payload.totalCents());
        delivery.setCurrency(payload.currency());
        delivery.setCreatedAt(OffsetDateTime.now());
        delivery.setDropoff(toDropoff(payload.deliveryAddress()));
        return delivery;
    }

    private Dropoff toDropoff(OrderReadyAddress address) {
        if (isBlank(address.recipientName()) || isBlank(address.phone()) || isBlank(address.line1()) || isBlank(address.city())) {
            throw new IllegalArgumentException("invalid delivery_address");
        }
        if (address.lat() != null && (address.lat() < -90 || address.lat() > 90)) {
            throw new IllegalArgumentException("invalid delivery_address");
        }
        if (address.lng() != null && (address.lng() < -180 || address.lng() > 180)) {
            throw new IllegalArgumentException("invalid delivery_address");
        }

        Dropoff dropoff = new Dropoff();
        dropoff.setRecipientName(address.recipientName());
        dropoff.setPhone(address.phone());
        dropoff.setLine1(address.line1());
        dropoff.setLine2(address.line2());
        dropoff.setCity(address.city());
        dropoff.setNotes(address.notes());
        dropoff.setLat(address.lat());
        dropoff.setLng(address.lng());
        return dropoff;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
