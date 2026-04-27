package com.example.ordersapi.orders;

import com.example.ordersapi.AbstractIntegrationTest;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderFlowIntegrationTest extends AbstractIntegrationTest {

    @Test
    void customerAndOrderFlow_ShouldCreateCustomerAndOrder_WhenTokenIsValid() throws Exception {
        String accessToken = registerAndGetAccessToken("order-owner@example.com");

        String createCustomerBody = """
                {
                  "fullName": "Customer One",
                  "email": "customer1@example.com"
                }
                """;

        String createCustomerResponseBody = mockMvc.perform(post("/customers")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(createCustomerBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode customerJson = objectMapper.readTree(createCustomerResponseBody);
        long customerId = customerJson.get("id").asLong();

        assertThat(customerJson.get("fullName").asText()).isEqualTo("Customer One");
        assertThat(customerJson.get("email").asText()).isEqualTo("customer1@example.com");

        String createOrderBody = """
                {
                  "customerId": %d,
                  "itemName": "Keyboard",
                  "quantity": 2,
                  "totalAmount": 2500
                }
                """.formatted(customerId);

        String createOrderResponseBody = mockMvc.perform(post("/orders")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(createOrderBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode orderJson = objectMapper.readTree(createOrderResponseBody);
        long orderId = orderJson.get("id").asLong();

        assertThat(orderJson.get("customerId").asLong()).isEqualTo(customerId);
        assertThat(orderJson.get("customerName").asText()).isEqualTo("Customer One");
        assertThat(orderJson.get("customerEmail").asText()).isEqualTo("customer1@example.com");
        assertThat(orderJson.get("itemName").asText()).isEqualTo("Keyboard");
        assertThat(orderJson.get("quantity").asInt()).isEqualTo(2);
        assertThat(new BigDecimal(orderJson.get("totalAmount").asText()))
                .isEqualByComparingTo(BigDecimal.valueOf(2500));

        String getOrderResponseBody = mockMvc.perform(get("/orders/{orderId}", orderId)
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode fetchedOrderJson = objectMapper.readTree(getOrderResponseBody);

        assertThat(fetchedOrderJson.get("id").asLong()).isEqualTo(orderId);
        assertThat(fetchedOrderJson.get("customerId").asLong()).isEqualTo(customerId);
        assertThat(fetchedOrderJson.get("itemName").asText()).isEqualTo("Keyboard");
    }

    @Test
    void createOrder_ShouldReturnNotFound_WhenCustomerDoesNotExist() throws Exception {
        String accessToken = registerAndGetAccessToken("missing-customer@example.com");

        String requestBody = """
                {
                  "customerId": 999,
                  "itemName": "Mouse",
                  "quantity": 1,
                  "totalAmount": 900
                }
                """;

        String responseBody = mockMvc.perform(post("/orders")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isNotFound())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode responseJson = objectMapper.readTree(responseBody);

        assertThat(responseJson.get("statusCode").asInt()).isEqualTo(404);
        assertThat(responseJson.get("error").asText()).isEqualTo("Not Found");
        assertThat(responseJson.get("message").asText())
                .isEqualTo("Customer with ID 999 was not found");
    }
}