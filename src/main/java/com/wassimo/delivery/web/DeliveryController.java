package com.wassimo.delivery.web;

import com.wassimo.delivery.domain.repository.DeliveryRepository;
import com.wassimo.delivery.domain.enums.DeliveryStatus;
import com.wassimo.delivery.security.Caller;
import com.wassimo.delivery.web.dto.DeliveryResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.Map;

@RestController
public class DeliveryController {

    private final DeliveryRepository deliveries;

    public DeliveryController(DeliveryRepository deliveries) {
        this.deliveries = deliveries;
    }

    @GetMapping("/deliveries/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id, HttpServletRequest request) {
        Caller caller = Caller.from(request);
        if (!caller.hasPermission("deliveries.read")) {
            return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
        }

        var delivery = deliveries.findById(id).orElse(null);
        if (delivery == null) {
            return ResponseEntity.status(404).body(Map.of("error", "not_found"));
        }

        boolean allowed = caller.isAdmin()
                || caller.userId().equals(delivery.getUserId())
                || caller.userId().equals(delivery.getCourierId());
        if (!allowed) {
            return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
        }

        return ResponseEntity.ok(Map.of("delivery", DeliveryResponse.from(delivery)));
    }

    @GetMapping(value = "/deliveries", params = "order_id")
    public ResponseEntity<?> getByOrderId(@RequestParam("order_id") Long orderId, HttpServletRequest request) {
        Caller caller = Caller.from(request);
        if (!caller.hasPermission("deliveries.read")) {
            return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
        }

        var delivery = deliveries.findByOrderId(orderId).orElse(null);
        if (delivery == null || (!caller.isAdmin() && !caller.userId().equals(delivery.getUserId()))) {
            return ResponseEntity.status(404).body(Map.of("error", "not_found"));
        }

        return ResponseEntity.ok(Map.of("delivery", DeliveryResponse.from(delivery)));
    }

    @GetMapping(value = "/deliveries", params = "status")
    public ResponseEntity<?> listByStatus(@RequestParam("status") String status, HttpServletRequest request) {
        Caller caller = Caller.from(request);
        if (!"available".equals(status)) {
            return ResponseEntity.badRequest().body(Map.of("error", "invalid_status"));
        }
        if (!caller.hasPermission("deliveries.accept")) {
            return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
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
            return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
        }

        var delivery = deliveries.findById(id).orElse(null);
        if (delivery == null) {
            return ResponseEntity.status(404).body(Map.of("error", "not_found"));
        }

        if (delivery.getStatus() == DeliveryStatus.CLAIMED && caller.userId().equals(delivery.getCourierId())) {
            return ResponseEntity.ok(Map.of("delivery", DeliveryResponse.from(delivery)));
        }

        int updated = deliveries.claim(id, caller.userId(), OffsetDateTime.now(), DeliveryStatus.CREATED, DeliveryStatus.CLAIMED);
        if (updated == 1) {
            var claimed = deliveries.findById(id).orElseThrow();
            return ResponseEntity.ok(Map.of("delivery", DeliveryResponse.from(claimed)));
        }

        return ResponseEntity.status(409).body(Map.of("error", "already_claimed"));
    }

    @PostMapping("/deliveries/{id}/pickup")
    @Transactional
    public ResponseEntity<?> pickup(@PathVariable Long id, HttpServletRequest request) {
        Caller caller = Caller.from(request);
        if (!caller.hasPermission("deliveries.pickup")) {
            return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
        }

        var delivery = deliveries.findById(id).orElse(null);
        if (delivery == null) {
            return ResponseEntity.status(404).body(Map.of("error", "not_found"));
        }
        if (!caller.userId().equals(delivery.getCourierId())) {
            return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
        }

        int updated = deliveries.pickup(id, caller.userId(), OffsetDateTime.now(), DeliveryStatus.CLAIMED, DeliveryStatus.PICKED_UP);
        if (updated == 1) {
            var picked = deliveries.findById(id).orElseThrow();
            return ResponseEntity.ok(Map.of("delivery", DeliveryResponse.from(picked)));
        }

        return ResponseEntity.status(409).body(Map.of("error", "wrong_state"));
    }
}
