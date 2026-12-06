package com.wassimo.delivery.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class Dropoff {

    @Column(name = "dropoff_recipient_name", nullable = false)
    private String recipientName;

    @Column(name = "dropoff_phone", nullable = false)
    private String phone;

    @Column(name = "dropoff_line1", nullable = false)
    private String line1;

    @Column(name = "dropoff_line2")
    private String line2;

    @Column(name = "dropoff_city", nullable = false)
    private String city;

    @Column(name = "dropoff_notes")
    private String notes;

    @Column(name = "dropoff_lat")
    private Double lat;

    @Column(name = "dropoff_lng")
    private Double lng;
}
