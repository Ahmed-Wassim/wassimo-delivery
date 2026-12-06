package com.wassimo.delivery.domain.converter;

import jakarta.persistence.AttributeConverter;
import com.wassimo.delivery.domain.enums.DeliveryStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class DeliveryStatusConverter implements AttributeConverter<DeliveryStatus, String> {

    @Override
    public String convertToDatabaseColumn(DeliveryStatus status) {
        return status == null ? null : status.name().toLowerCase();
    }

    @Override
    public DeliveryStatus convertToEntityAttribute(String value) {
        return value == null ? null : DeliveryStatus.valueOf(value.toUpperCase());
    }
}
