package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.*;
import com.stockpilot.backend.dto.SalesOrder.SalesOrderItemRequest;
import com.stockpilot.backend.dto.SalesOrder.SalesOrderRequest;
import com.stockpilot.backend.dto.SalesOrder.SalesOrderResponse;
import com.stockpilot.backend.entity.*;
import com.stockpilot.backend.exception.*;
import com.stockpilot.backend.repository.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SalesOrderServiceImplTest {

    @Mock
    private SalesOrderRespository salesOrderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SalesOrderServiceImpl salesOrderService;

    @Test
    void shouldCreateSalesOrderSuccessfully() {

        Customer customer = mock(Customer.class);
        AppUser user = mock(AppUser.class);
        Product product = mock(Product.class);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customer.isActive()).thenReturn(true);
        when(customer.getId()).thenReturn(1L);
        when(customer.getName()).thenReturn("ABC Customer");

        when(userRepository.findByEmailIgnoreCase("admin@test.com"))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(1L);
        when(user.getName()).thenReturn("Admin");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(product.isActive()).thenReturn(true);
        when(product.getId()).thenReturn(1L);
        when(product.getName()).thenReturn("Keyboard");
        when(product.getSku()).thenReturn("KEY-001");
        when(product.getSellingPrice())
                .thenReturn(new BigDecimal("1000.00"));

        when(salesOrderRepository.save(any(SalesOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SalesOrderRequest request = new SalesOrderRequest(
                1L,
                List.of(
                        new


                                SalesOrderItemRequest(1L, 2)
                ),
                "Customer office equipment order"
        );

        SalesOrderResponse response =
                salesOrderService.createSalesOrder(
                        request,
                        "admin@test.com"
                );

        assertEquals(
                new BigDecimal("2000.00"),
                response.totalAmount()
        );

        assertEquals(SalesOrderStatus.CREATED, response.status());

        assertEquals(1, response.items().size());

        assertEquals(2, response.items().get(0).quantity());

        assertEquals(
                new BigDecimal("1000.00"),
                response.items().get(0).unitPrice()
        );

        assertEquals(
                new BigDecimal("2000.00"),
                response.items().get(0).lineTotal()
        );

        verify(salesOrderRepository).save(any(SalesOrder.class));

        verify(product, never()).setQuantityInStock(anyInt());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldThrowExceptionWhenCustomerIsInactive() {

        Customer customer = mock(Customer.class);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customer.isActive()).thenReturn(false);

        SalesOrderRequest request = new SalesOrderRequest(
                1L,
                List.of(new SalesOrderItemRequest(1L, 2)),
                "Test order"
        );

        assertThrows(
                InvalidSalesOrderException.class,
                () -> salesOrderService.createSalesOrder(
                        request, "admin@test.com"
                )
        );

        verifyNoInteractions(userRepository);
        verifyNoInteractions(salesOrderRepository);
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {

        Customer customer = mock(Customer.class);
        AppUser user = mock(AppUser.class);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));
        when(customer.isActive()).thenReturn(true);

        when(userRepository.findByEmailIgnoreCase("admin@test.com"))
                .thenReturn(Optional.of(user));

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        SalesOrderRequest request = new SalesOrderRequest(
                1L,
                List.of(new SalesOrderItemRequest(1L, 2)),
                "Test order"
        );

        assertThrows(
                ProductNotFoundException.class,
                () -> salesOrderService.createSalesOrder(
                        request, "admin@test.com"
                )
        );

        verify(salesOrderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenProductIsInactive() {

        Customer customer = mock(Customer.class);
        AppUser user = mock(AppUser.class);
        Product product = mock(Product.class);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));
        when(customer.isActive()).thenReturn(true);

        when(userRepository.findByEmailIgnoreCase("admin@test.com"))
                .thenReturn(Optional.of(user));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(product.isActive()).thenReturn(false);
        when(product.getName()).thenReturn("Keyboard");

        SalesOrderRequest request = new SalesOrderRequest(
                1L,
                List.of(new SalesOrderItemRequest(1L, 2)),
                "Test order"
        );

        assertThrows(
                InvalidSalesOrderException.class,
                () -> salesOrderService.createSalesOrder(
                        request, "admin@test.com"
                )
        );

        verify(salesOrderRepository, never()).save(any());
    }


}