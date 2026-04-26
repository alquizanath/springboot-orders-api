package com.example.ordersapi.customers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.ordersapi.customers.dto.CreateCustomerRequest;
import com.example.ordersapi.customers.dto.CustomerResponse;
import com.example.ordersapi.customers.exception.CustomerNotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void createCustomer_ShouldCreateCustomer() {
        CreateCustomerRequest request = new CreateCustomerRequest();

        ReflectionTestUtils.setField(request, "fullName", "Nathaniel Alquiza");
        ReflectionTestUtils.setField(request, "email", "nath@example.com");

        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer customer = invocation.getArgument(0);
            ReflectionTestUtils.setField(customer, "id", 1L);
            return customer;
        });

        CustomerResponse response = customerService.createCustomer(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.fullName()).isEqualTo("Nathaniel Alquiza");
        assertThat(response.email()).isEqualTo("nath@example.com");
        assertThat(response.orderCount()).isZero();

        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void getCustomerById_ShouldReturnCustomer_WhenCustomerExists() {
        Customer customer = new Customer("Nathaniel Alquiza", "nath@example.com");
        ReflectionTestUtils.setField(customer, "id", 1L);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        CustomerResponse response = customerService.getCustomerById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.fullName()).isEqualTo("Nathaniel Alquiza");
        assertThat(response.email()).isEqualTo("nath@example.com");

        verify(customerRepository).findById(1L);
    }

    @Test
    void getCustomerById_ShouldThrowCustomerNotFoundException_WhenCustomerDoesNotExist() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(999L))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessage("Customer with ID 999 was not found");

        verify(customerRepository).findById(999L);
    }

    @Test
    void findCustomerOrThrow_ShouldReturnCustomer_WhenCustomerExists() {
        Customer customer = new Customer("Nathaniel Alquiza", "nath@example.com");
        ReflectionTestUtils.setField(customer, "id", 1L);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        Customer result = customerService.findCustomerOrThrow(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFullName()).isEqualTo("Nathaniel Alquiza");

        verify(customerRepository).findById(1L);
    }
}