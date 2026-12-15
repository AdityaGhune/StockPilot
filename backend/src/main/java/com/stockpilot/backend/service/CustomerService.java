package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.CustomerRequest;
import com.stockpilot.backend.dto.CustomerResponse;
import com.stockpilot.backend.dto.CustomerUpdateRequest;

import java.util.List;

public interface CustomerService {

    CustomerResponse createCustomer(CustomerRequest request);

    List<CustomerResponse> getAllCustomers();

    CustomerResponse getCustomerById(Long id);

    CustomerResponse updateCustomer(Long id, CustomerUpdateRequest request);

    void deactivateCustomer(Long id);
}
