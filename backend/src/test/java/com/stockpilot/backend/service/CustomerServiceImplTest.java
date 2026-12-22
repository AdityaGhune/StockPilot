package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.customer.CustomerRequest;
import com.stockpilot.backend.dto.customer.CustomerResponse;
import com.stockpilot.backend.dto.customer.CustomerUpdateRequest;
import com.stockpilot.backend.entity.Customer;
import com.stockpilot.backend.exception.CustomerNotFoundException;
import com.stockpilot.backend.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    private Customer customer;

    @BeforeEach
    void setUp(){
        customer = new Customer(
                "Rahul Sharma",
                "rahul@example.com",
                "9876543210",
                "Pune"
        );
    }

    @Test
    void ShouldCreateCustomerSuccessfully(){
        CustomerRequest request = new CustomerRequest(
                "Rahul Sharma",
                "rahul@example.com",
                "9876543210",
                "Pune"
        );

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponse response = customerService.createCustomer(request);

        assertEquals("Rahul Sharma", response.name());
        assertEquals("rahul@example.com", response.email());
        assertTrue(response.active());

        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void ShouldReturnAllActiveCustomer(){
        when(customerRepository.findAllByActiveTrue())
                .thenReturn(List.of(customer));

        List<CustomerResponse> response = customerService.getAllCustomers();

        assertEquals(1, response.size());
        assertEquals("Rahul Sharma", response.get(0).name());
    }

    @Test
    void shouldReturnCustomerById(){
        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        CustomerResponse response = customerService.getCustomerById(1L);

        assertEquals("Rahul Sharma", response.name());
    }

    @Test
    void ShouldThrowExceptionWhenCustomerNotFound(){
        when(customerRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                CustomerNotFoundException.class,
                () -> customerService.getCustomerById(999L)
        );
    }

    @Test
    void shouldUpdateCustomerSuccessfully() {

        CustomerUpdateRequest request = new CustomerUpdateRequest(
                "Amit Sharma",
                "amit@example.com",
                "9999999999",
                "Mumbai"
        );

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponse response = customerService.updateCustomer(1L, request);

        assertEquals("Amit Sharma", response.name());
        assertEquals("amit@example.com", response.email());
        assertEquals("Mumbai", response.address());
    }

    @Test
    void ShouldDeactivateCustomerSuccessfully(){
        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        customerService.deactivateCustomer(1L);

        assertFalse(customer.isActive());

        verify(customerRepository).save(customer);
    }
}
