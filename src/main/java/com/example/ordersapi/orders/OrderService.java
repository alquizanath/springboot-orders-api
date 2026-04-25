package com.example.ordersapi.orders;

import com.example.ordersapi.common.dto.PageResponse;
import com.example.ordersapi.customers.Customer;
import com.example.ordersapi.customers.CustomerService;
import com.example.ordersapi.orders.dto.CreateOrderRequest;
import com.example.ordersapi.orders.dto.OrderResponse;
import com.example.ordersapi.orders.dto.UpdateOrderRequest;
import com.example.ordersapi.orders.exception.OrderNotFoundException;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerService customerService;

    public OrderService(
            OrderRepository orderRepository,
            CustomerService customerService) {
        this.orderRepository = orderRepository;
        this.customerService = customerService;
    }

    public PageResponse<OrderResponse> getAllOrders(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Order> orderPage = orderRepository.findAll(pageable);

        List<OrderResponse> orders = orderPage.getContent()
                .stream()
                .map(OrderResponse::fromEntity)
                .toList();

        return new PageResponse<>(
                orders,
                orderPage.getNumber(),
                orderPage.getSize(),
                orderPage.getTotalElements(),
                orderPage.getTotalPages(),
                orderPage.hasNext(),
                orderPage.hasPrevious());
    }

    public OrderResponse getOrderById(Long orderId) {
        Order order = findOrderOrThrow(orderId);

        return OrderResponse.fromEntity(order);
    }

    public OrderResponse createOrder(CreateOrderRequest request) {
        Customer customer = customerService.findCustomerOrThrow(request.getCustomerId());

        Order order = new Order(
                customer,
                request.getItemName(),
                request.getQuantity(),
                request.getTotalAmount());

        Order savedOrder = orderRepository.save(order);

        return OrderResponse.fromEntity(savedOrder);
    }

    public OrderResponse updateOrder(Long orderId, UpdateOrderRequest request) {
        Order order = findOrderOrThrow(orderId);
        Customer customer = customerService.findCustomerOrThrow(request.getCustomerId());

        order.updateDetails(
                customer,
                request.getItemName(),
                request.getQuantity(),
                request.getTotalAmount());

        Order savedOrder = orderRepository.save(order);

        return OrderResponse.fromEntity(savedOrder);
    }

    public void deleteOrder(Long orderId) {
        Order order = findOrderOrThrow(orderId);

        orderRepository.delete(order);
    }

    private Order findOrderOrThrow(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }
}