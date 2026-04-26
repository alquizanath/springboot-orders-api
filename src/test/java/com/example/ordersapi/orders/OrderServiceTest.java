package com.example.ordersapi.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.ordersapi.customers.Customer;
import com.example.ordersapi.customers.CustomerService;
import com.example.ordersapi.orders.dto.CreateOrderRequest;
import com.example.ordersapi.orders.dto.OrderResponse;
import com.example.ordersapi.orders.dto.UpdateOrderRequest;
import com.example.ordersapi.orders.exception.OrderNotFoundException;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_ShouldCreateOrder_WhenCustomerExists() {
        Customer customer = createCustomer(1L);

        CreateOrderRequest request = new CreateOrderRequest();

        ReflectionTestUtils.setField(request, "customerId", 1L);
        ReflectionTestUtils.setField(request, "itemName", "Keyboard");
        ReflectionTestUtils.setField(request, "quantity", 2);
        ReflectionTestUtils.setField(request, "totalAmount", BigDecimal.valueOf(2500));

        when(customerService.findCustomerOrThrow(1L)).thenReturn(customer);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            ReflectionTestUtils.setField(order, "id", 10L);
            return order;
        });

        OrderResponse response = orderService.createOrder(request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.customerId()).isEqualTo(1L);
        assertThat(response.customerName()).isEqualTo("Nathaniel Alquiza");
        assertThat(response.customerEmail()).isEqualTo("nath@example.com");
        assertThat(response.itemName()).isEqualTo("Keyboard");
        assertThat(response.quantity()).isEqualTo(2);
        assertThat(response.totalAmount()).isEqualByComparingTo(BigDecimal.valueOf(2500));

        verify(customerService).findCustomerOrThrow(1L);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void getOrderById_ShouldReturnOrder_WhenOrderExists() {
        Customer customer = createCustomer(1L);
        Order order = createOrder(10L, customer);

        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.getOrderById(10L);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.customerId()).isEqualTo(1L);
        assertThat(response.itemName()).isEqualTo("Keyboard");

        verify(orderRepository).findById(10L);
    }

    @Test
    void getOrderById_ShouldThrowOrderNotFoundException_WhenOrderDoesNotExist() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(999L))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessage("Order with ID 999 was not found");

        verify(orderRepository).findById(999L);
    }

    @Test
    void updateOrder_ShouldUpdateOrder_WhenOrderAndCustomerExist() {
        Customer oldCustomer = createCustomer(1L);
        Customer newCustomer = new Customer("Customer Two", "customer2@example.com");
        ReflectionTestUtils.setField(newCustomer, "id", 2L);

        Order order = createOrder(10L, oldCustomer);

        UpdateOrderRequest request = new UpdateOrderRequest();

        ReflectionTestUtils.setField(request, "customerId", 2L);
        ReflectionTestUtils.setField(request, "itemName", "Mouse");
        ReflectionTestUtils.setField(request, "quantity", 1);
        ReflectionTestUtils.setField(request, "totalAmount", BigDecimal.valueOf(900));

        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(customerService.findCustomerOrThrow(2L)).thenReturn(newCustomer);
        when(orderRepository.save(order)).thenReturn(order);

        OrderResponse response = orderService.updateOrder(10L, request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.customerId()).isEqualTo(2L);
        assertThat(response.customerName()).isEqualTo("Customer Two");
        assertThat(response.itemName()).isEqualTo("Mouse");
        assertThat(response.quantity()).isEqualTo(1);
        assertThat(response.totalAmount()).isEqualByComparingTo(BigDecimal.valueOf(900));

        verify(orderRepository).findById(10L);
        verify(customerService).findCustomerOrThrow(2L);
        verify(orderRepository).save(order);
    }

    @Test
    void deleteOrder_ShouldDeleteOrder_WhenOrderExists() {
        Customer customer = createCustomer(1L);
        Order order = createOrder(10L, customer);

        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        orderService.deleteOrder(10L);

        verify(orderRepository).findById(10L);
        verify(orderRepository).delete(order);
    }

    private Customer createCustomer(Long id) {
        Customer customer = new Customer("Nathaniel Alquiza", "nath@example.com");
        ReflectionTestUtils.setField(customer, "id", id);
        return customer;
    }

    private Order createOrder(Long id, Customer customer) {
        Order order = new Order(
                customer,
                "Keyboard",
                2,
                BigDecimal.valueOf(2500));
        ReflectionTestUtils.setField(order, "id", id);
        return order;
    }
}