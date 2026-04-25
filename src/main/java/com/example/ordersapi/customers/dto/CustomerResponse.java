package com.example.ordersapi.customers.dto;

import com.example.ordersapi.customers.Customer;
import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String fullName,
        String email,
        int orderCount,
        LocalDateTime createdAt) {
    public static CustomerResponse fromEntity(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getOrders().size(),
                customer.getCreatedAt());
    }
}