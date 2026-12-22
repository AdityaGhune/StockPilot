package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.supplier.SupplierRequest;
import com.stockpilot.backend.dto.supplier.SupplierUpdateRequest;
import com.stockpilot.backend.dto.supplier.SupplierResponse;
import com.stockpilot.backend.entity.Supplier;
import com.stockpilot.backend.exception.SupplierNotFoundException;
import com.stockpilot.backend.repository.SupplierRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
public class SupplierServiceImplTest {

    @InjectMocks
    private SupplierServiceImpl supplierService;

    @Mock
    private SupplierRepository supplierRepository;

    private Supplier supplier;

    @BeforeEach
    void setUp() {
         supplier = new Supplier(
                "ABC Electronics",
                "Rahul Sharma",
                "rahul@abc.com",
                "9876543210",
                "Pune"
        );
    }

    @Test
    void ShouldCreateSupplierSuccessfully() {
        SupplierRequest request = new SupplierRequest(
                "ABC Electronics",
                "Rahul Sharma",
                "rahul@abc.com",
                "9876543210",
                "Pune"
        );


        when(supplierRepository.save(any(Supplier.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SupplierResponse response = supplierService.createSupplier(request);

        assertEquals("ABC Electronics", response.name());
        assertEquals("Rahul Sharma", response.contactPerson());
        assertTrue(response.active());

        verify(supplierRepository).save(any(Supplier.class));
    }

    @Test
    void shouldReturnAllSuppliers() {

        when(supplierRepository.findAll())
                .thenReturn(List.of(supplier));

        List<SupplierResponse> response = supplierService.getAllSuppliers();

        assertEquals(1, response.size());
        assertEquals("ABC Electronics", response.get(0).name());
    }

    @Test
    void shouldReturnSupplierById() {

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));

        SupplierResponse response = supplierService.getSupplierById(1L);

        assertEquals("ABC Electronics", response.name());
    }

    @Test
    void shouldThrowExceptionWhenSupplierNotFound() {

        when(supplierRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                SupplierNotFoundException.class,
                () -> supplierService.getSupplierById(999L)
        );
    }
    @Test
    void shouldUpdateSupplierSuccessfully() {

        SupplierUpdateRequest request = new SupplierUpdateRequest(
                "Updated Electronics",
                "Amit Sharma",
                "amit@abc.com",
                "9999999999",
                "Mumbai"
        );

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));

        when(supplierRepository.save(any(Supplier.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SupplierResponse response = supplierService.updateSupplier(1L, request);

        assertEquals("Updated Electronics", response.name());
        assertEquals("Amit Sharma", response.contactPerson());
        assertEquals("Mumbai", response.address());
    }

    @Test
    void shouldDeactivateSupplierSuccessfully() {

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));

        supplierService.deactivateSupplier(1L);

        assertFalse(supplier.isActive());

        verify(supplierRepository).save(supplier);
    }

}
