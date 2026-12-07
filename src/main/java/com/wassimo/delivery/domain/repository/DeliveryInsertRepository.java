package com.wassimo.delivery.domain.repository;

import com.wassimo.delivery.domain.model.Delivery;

public interface DeliveryInsertRepository {

    int insertIgnore(Delivery delivery);
}
