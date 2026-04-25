package com.example.ordersapi.customers;

import com.example.ordersapi.customers.dto.CreateCustomerRequest;
import com.example.ordersapi.customers.dto.CustomerResponse;
import com.example.ordersapi.customers.exception.CustomerNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(CustomerResponse::fromEntity)
                .toList();
    }

    public CustomerResponse getCustomerById(Long customerId) {
        Customer customer = findCustomerOrThrow(customerId);

        return CustomerResponse.fromEntity(customer);
    }

    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        Customer customer = new Customer(
                request.getFullName(),
                request.getEmail());

        Customer savedCustomer = customerRepository.save(customer);

        return CustomerResponse.fromEntity(savedCustomer);
    }

    public Customer findCustomerOrThrow(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
    }
}