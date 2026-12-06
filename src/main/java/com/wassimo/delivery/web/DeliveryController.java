package com.wassimo.delivery.web;

import com.wassimo.delivery.domain.DeliveryRepository;
import com.wassimo.delivery.security.Caller;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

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

        return deliveries.findById(id)
                .map(delivery -> {
                    boolean allowed = caller.isAdmin()
                            || caller.userId().equals(delivery.getUserId())
                            || caller.userId().equals(delivery.getCourierId());
                    if (!allowed) {
                        return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
                    }
                    return ResponseEntity.ok(Map.of("delivery", DeliveryResponse.from(delivery)));
                })
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "not_found")));
    }
}
