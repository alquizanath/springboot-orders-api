package com.example.ordersapi.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.ordersapi.orders.dto.OrderResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @Test
    void getOrderById_ShouldReturnOkResponse() {
        OrderController orderController = new OrderController(orderService);

        OrderResponse orderResponse = new OrderResponse(
                1L,
                10L,
                "Nathaniel Alquiza",
                "nath@example.com",
                "Keyboard",
                2,
                BigDecimal.valueOf(2500),
                LocalDateTime.now());

        when(orderService.getOrderById(1L)).thenReturn(orderResponse);

        ResponseEntity<OrderResponse> response = orderController.getOrderById(1L);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(1L);
        assertThat(response.getBody().itemName()).isEqualTo("Keyboard");

        verify(orderService).getOrderById(1L);
    }
}