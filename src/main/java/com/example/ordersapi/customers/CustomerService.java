package com.example.ordersapi.customers;

import com.example.ordersapi.common.dto.PageResponse;
import com.example.ordersapi.customers.dto.CreateCustomerRequest;
import com.example.ordersapi.customers.dto.CustomerResponse;
import com.example.ordersapi.customers.exception.CustomerNotFoundException;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public PageResponse<CustomerResponse> getAllCustomers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Customer> customerPage = customerRepository.findAll(pageable);

        List<CustomerResponse> customers = customerPage.getContent()
                .stream()
                .map(CustomerResponse::fromEntity)
                .toList();

        return new PageResponse<>(
                customers,
                customerPage.getNumber(),
                customerPage.getSize(),
                customerPage.getTotalElements(),
                customerPage.getTotalPages(),
                customerPage.hasNext(),
                customerPage.hasPrevious());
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