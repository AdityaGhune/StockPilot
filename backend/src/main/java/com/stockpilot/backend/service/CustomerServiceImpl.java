package com.stockpilot.backend.service;


import com.stockpilot.backend.dto.customer.CustomerRequest;
import com.stockpilot.backend.dto.customer.CustomerResponse;
import com.stockpilot.backend.dto.customer.CustomerUpdateRequest;
import com.stockpilot.backend.entity.Customer;
import com.stockpilot.backend.exception.CustomerNotFoundException;
import com.stockpilot.backend.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    private CustomerResponse mapToResponse(Customer customer) {

        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getAddress(),
                customer.isActive()
        );
    }

    @Override
    public CustomerResponse createCustomer(CustomerRequest request) {

        Customer customer = new Customer(
                request.name().trim(),
                request.email(),
                request.phone(),
                request.address()
        );

        Customer savedCustomer = customerRepository.save(customer);

        return mapToResponse(savedCustomer);
    }


    @Override
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAllByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(()-> new CustomerNotFoundException(
                        "No Customer with Id: "+id
                ));

        return mapToResponse(customer);
    }

    @Override
    public CustomerResponse updateCustomer(Long id, CustomerUpdateRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(()-> new CustomerNotFoundException(
                        "No Customer with Id: "+id
                ));

        customer.setName(request.name().trim());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        customer.setAddress(request.address());

        Customer updatedCustomer = customerRepository.save(customer);

        return mapToResponse(updatedCustomer);
    }

    @Override
    public void deactivateCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found with id: " + id
                ));

        customer.setActive(false);

        customerRepository.save(customer);
    }
}
