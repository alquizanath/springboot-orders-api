package com.example.ordersapi.orders.dto;

import com.example.ordersapi.orders.Order;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
        Long id,
        String customerName,
        String itemName,
        Integer quantity,
        BigDecimal totalAmount,
        LocalDateTime createdAt) {
    public static OrderResponse fromEntity(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerName(),
                order.getItemName(),
                order.getQuantity(),
                order.getTotalAmount(),
                order.getCreatedAt());
    }
}