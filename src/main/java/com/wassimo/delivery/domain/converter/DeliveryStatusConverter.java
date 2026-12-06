package com.wassimo.delivery.domain.converter;

import com.wassimo.delivery.domain.enums.DeliveryStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Locale;

@Converter(autoApply = true)
public class DeliveryStatusConverter implements AttributeConverter<DeliveryStatus, String> {

    @Override
    public String convertToDatabaseColumn(DeliveryStatus status) {
        return status == null ? null : status.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public DeliveryStatus convertToEntityAttribute(String value) {
        return value == null ? null : DeliveryStatus.valueOf(value.toUpperCase(Locale.ROOT));
    }
}
