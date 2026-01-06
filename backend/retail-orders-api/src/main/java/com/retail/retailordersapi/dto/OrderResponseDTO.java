package com.retail.retailordersapi.dto;

import com.retail.retailordersapi.model.Order;
import com.retail.retailordersapi.model.OrderStatus;

import java.math.BigDecimal;

public record OrderResponseDTO(
        Long id,
        String customerName,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal totalAmount,
        OrderStatus status
) {
    public static OrderResponseDTO fromEntity(Order order) {
        return new OrderResponseDTO(
                order.getId(),
                order.getCustomerName(),
                order.getProduct().getId(),
                order.getProduct().getName(),
                order.getQuantity(),
                order.getTotalAmount(),
                order.getStatus()
        );
    }
}