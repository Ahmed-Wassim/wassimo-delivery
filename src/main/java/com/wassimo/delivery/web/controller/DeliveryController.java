package com.wassimo.delivery.web.controller;

import com.wassimo.delivery.domain.enums.DeliveryStatus;
import com.wassimo.delivery.domain.model.Delivery;
import com.wassimo.delivery.domain.model.DeliveryOutbox;
import com.wassimo.delivery.domain.repository.DeliveryOutboxRepository;
import com.wassimo.delivery.domain.repository.DeliveryRepository;
import com.wassimo.delivery.security.Caller;
import com.wassimo.delivery.web.dto.DeliveryResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.json.JsonMapper;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
public class DeliveryController {

    private final DeliveryRepository deliveries;
    private final DeliveryOutboxRepository outbox;
    private final JsonMapper json;

    public DeliveryController(DeliveryRepository deliveries, DeliveryOutboxRepository outbox, JsonMapper json) {
        this.deliveries = deliveries;
        this.outbox = outbox;
        this.json = json;
    }

    @GetMapping("/deliveries/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id, HttpServletRequest request) {
        Caller caller = Caller.from(request);
        if (!caller.hasPermission("deliveries.read")) {
            return error(HttpStatus.FORBIDDEN, "forbidden");
        }

        Delivery delivery = deliveries.findById(id).orElse(null);
        if (delivery == null) {
            return error(HttpStatus.NOT_FOUND, "not_found");
        }

        boolean allowed = caller.hasPermission("deliveries.manage")
                || caller.userId().equals(delivery.getUserId())
                || caller.userId().equals(delivery.getCourierId());
        if (!allowed) {
            return error(HttpStatus.FORBIDDEN, "forbidden");
        }

        return deliveryResponse(delivery);
    }

    @GetMapping("/deliveries")
    public ResponseEntity<?> list(
            @RequestParam(value = "order_id", required = false) Long orderId,
            @RequestParam(value = "status", required = false) String status,
            HttpServletRequest request) {
        Caller caller = Caller.from(request);

        if (orderId != null && status == null) {
            return getByOrderId(orderId, caller);
        }
        if ("available".equals(status) && orderId == null) {
            return listAvailable(caller);
        }
        return error(HttpStatus.BAD_REQUEST, "invalid_status");
    }

    private ResponseEntity<?> getByOrderId(Long orderId, Caller caller) {
        if (!caller.hasPermission("deliveries.read")) {
            return error(HttpStatus.FORBIDDEN, "forbidden");
        }

        Delivery delivery = deliveries.findByOrderId(orderId).orElse(null);
        if (delivery == null) {
            return error(HttpStatus.NOT_FOUND, "not_found");
        }
        if (!caller.hasPermission("deliveries.manage") && !caller.userId().equals(delivery.getUserId())) {
            return error(HttpStatus.NOT_FOUND, "not_found");
        }

        return deliveryResponse(delivery);
    }

    private ResponseEntity<?> listAvailable(Caller caller) {
        if (!caller.hasPermission("deliveries.accept")) {
            return error(HttpStatus.FORBIDDEN, "forbidden");
        }

        var list = deliveries.findByStatusOrderByCreatedAtAsc(DeliveryStatus.CREATED)
                .stream()
                .map(DeliveryResponse::from)
                .toList();
        return ResponseEntity.ok(Map.of("deliveries", list));
    }

    @PostMapping("/deliveries/{id}/claim")
    @Transactional
    public ResponseEntity<?> claim(@PathVariable Long id, HttpServletRequest request) {
        Caller caller = Caller.from(request);
        if (!caller.hasPermission("deliveries.accept")) {
            return error(HttpStatus.FORBIDDEN, "forbidden");
        }

        Delivery delivery = deliveries.findById(id).orElse(null);
        if (delivery == null) {
            return error(HttpStatus.NOT_FOUND, "not_found");
        }
        if (caller.userId().equals(delivery.getCourierId())) {
            return deliveryResponse(delivery);
        }

        int updated = deliveries.claim(id, caller.userId(), OffsetDateTime.now());
        if (updated == 1) {
            return deliveryResponse(deliveries.findById(id).orElseThrow());
        }

        Delivery current = deliveries.findById(id).orElseThrow();
        if (caller.userId().equals(current.getCourierId())) {
            return deliveryResponse(current);
        }
        return error(HttpStatus.CONFLICT, "already_claimed");
    }

    @PostMapping("/deliveries/{id}/pickup")
    @Transactional
    public ResponseEntity<?> pickup(@PathVariable Long id, HttpServletRequest request) {
        Caller caller = Caller.from(request);
        if (!caller.hasPermission("deliveries.pickup")) {
            return error(HttpStatus.FORBIDDEN, "forbidden");
        }

        Delivery delivery = deliveries.findById(id).orElse(null);
        if (delivery == null) {
            return error(HttpStatus.NOT_FOUND, "not_found");
        }
        if (!caller.userId().equals(delivery.getCourierId())) {
            return error(HttpStatus.FORBIDDEN, "forbidden");
        }

        int updated = deliveries.pickup(id, caller.userId(), OffsetDateTime.now());
        Delivery current = deliveries.findById(id).orElseThrow();
        if (updated == 1 || current.getStatus() == DeliveryStatus.PICKED_UP
                || current.getStatus() == DeliveryStatus.COMPLETED) {
            return deliveryResponse(current);
        }
        return error(HttpStatus.CONFLICT, "wrong_state");
    }

    @PostMapping("/deliveries/{id}/complete")
    @Transactional
    public ResponseEntity<?> complete(@PathVariable Long id, HttpServletRequest request) {
        Caller caller = Caller.from(request);
        if (!caller.hasPermission("deliveries.complete")) {
            return error(HttpStatus.FORBIDDEN, "forbidden");
        }

        Delivery delivery = deliveries.findById(id).orElse(null);
        if (delivery == null) {
            return error(HttpStatus.NOT_FOUND, "not_found");
        }
        if (!caller.userId().equals(delivery.getCourierId())) {
            return error(HttpStatus.FORBIDDEN, "forbidden");
        }

        OffsetDateTime completedAt = OffsetDateTime.now();
        int updated = deliveries.complete(id, caller.userId(), completedAt);
        Delivery current = deliveries.findById(id).orElseThrow();
        if (updated == 1) {
            saveCompletedOutbox(current, completedAt);
            return deliveryResponse(current);
        }
        if (current.getStatus() == DeliveryStatus.COMPLETED) {
            return deliveryResponse(current);
        }
        return error(HttpStatus.CONFLICT, "wrong_state");
    }

    private ResponseEntity<?> deliveryResponse(Delivery delivery) {
        return ResponseEntity.ok(Map.of("delivery", DeliveryResponse.from(delivery)));
    }

    private ResponseEntity<?> error(HttpStatus status, String code) {
        return ResponseEntity.status(status).body(Map.of("error", code));
    }

    private void saveCompletedOutbox(Delivery delivery, OffsetDateTime completedAt) {
        String eventId = UUID.randomUUID().toString();
        Map<String, Object> payload = Map.of(
                "event_id", eventId,
                "event_type", "delivery.completed",
                "version", "1",
                "occurred_at", completedAt.toString(),
                "correlation_id", "order:" + delivery.getOrderId(),
                "producer", "wassimo-delivery",
                "payload", Map.of(
                        "delivery_id", delivery.getId(),
                        "order_id", delivery.getOrderId(),
                        "courier_id", delivery.getCourierId(),
                        "completed_at", completedAt.toString()
                )
        );

        DeliveryOutbox outboxRow = new DeliveryOutbox();
        outboxRow.setEventId(UUID.fromString(eventId));
        outboxRow.setEventType("delivery.completed");
        outboxRow.setPayload(json.writeValueAsString(payload));
        outboxRow.setStatus("pending");
        outboxRow.setAttempts(0);
        outboxRow.setNextRetryAt(OffsetDateTime.now());
        outboxRow.setCreatedAt(OffsetDateTime.now());
        outbox.save(outboxRow);
    }
}
