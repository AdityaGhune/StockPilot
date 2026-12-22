package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.customer.CustomerRequest;
import com.stockpilot.backend.dto.customer.CustomerResponse;
import com.stockpilot.backend.dto.customer.CustomerUpdateRequest;

import java.util.List;

public interface CustomerService {

    CustomerResponse createCustomer(CustomerRequest request);

    List<CustomerResponse> getAllCustomers();

    CustomerResponse getCustomerById(Long id);

    CustomerResponse updateCustomer(Long id, CustomerUpdateRequest request);

    void deactivateCustomer(Long id);
}
