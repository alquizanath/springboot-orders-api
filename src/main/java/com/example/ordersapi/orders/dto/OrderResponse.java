package com.example.ordersapi.orders.dto;

import com.example.ordersapi.orders.Order;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
        Long id,
        Long customerId,
        String customerName,
        String customerEmail,
        String itemName,
        Integer quantity,
        BigDecimal totalAmount,
        LocalDateTime createdAt) {
    public static OrderResponse fromEntity(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getCustomer().getFullName(),
                order.getCustomer().getEmail(),
                order.getItemName(),
                order.getQuantity(),
                order.getTotalAmount(),
                order.getCreatedAt());
    }
}