package com.retail.retailordersapi.model.converter;

import com.retail.retailordersapi.model.OrderStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class OrderStatusConverter implements AttributeConverter<OrderStatus, Integer> {

    @Override
    public Integer convertToDatabaseColumn(OrderStatus status) {
        if (status == null) {
            return null;
        }
        return status.getId();
    }

    @Override
    public OrderStatus convertToEntityAttribute(Integer id) {
        if (id == null) {
            return null;
        }
        return OrderStatus.fromId(id);
    }

}