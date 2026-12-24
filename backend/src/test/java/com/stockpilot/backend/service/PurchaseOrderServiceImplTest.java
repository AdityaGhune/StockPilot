package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.*;
import com.stockpilot.backend.dto.purchaseOrder.PurchaseOrderItemRequest;
import com.stockpilot.backend.dto.purchaseOrder.PurchaseOrderRequest;
import com.stockpilot.backend.dto.purchaseOrder.PurchaseOrderResponse;
import com.stockpilot.backend.entity.*;
import com.stockpilot.backend.exception.*;
import com.stockpilot.backend.repository.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PurchaseOrderServiceImplTest {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PurchaseOrderServiceImpl purchaseOrderService;

    @Test
    void shouldCreatePurchaseOrderSuccessfully() {

        Supplier supplier = mock(Supplier.class);
        AppUser user = mock(AppUser.class);
        Product product = mock(Product.class);

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));

        when(supplier.isActive()).thenReturn(true);
        when(supplier.getId()).thenReturn(1L);
        when(supplier.getName()).thenReturn("ABC Suppliers");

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

        when(purchaseOrderRepository.save(any(PurchaseOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PurchaseOrderRequest request = new PurchaseOrderRequest(
                1L,
                List.of(
                        new PurchaseOrderItemRequest(
                                1L,
                                10,
                                new BigDecimal("500.00")
                        )
                ),
                "December purchase"
        );

        PurchaseOrderResponse response =
                purchaseOrderService.createPurchaseOrder(
                        request,
                        "admin@test.com"
                );


        assertEquals(
                new BigDecimal("5000.00"),
                response.totalAmount()
        );

        assertEquals(PurchaseOrderStatus.ORDERED, response.status());
        assertEquals(1, response.items().size());

        assertEquals(10, response.items().get(0).quantity());

        assertEquals(
                new BigDecimal("5000.00"),
                response.items().get(0).lineTotal()
        );


        verify(purchaseOrderRepository).save(any(PurchaseOrder.class));

        verify(product, never()).setQuantityInStock(anyInt());
    }

    @Test
    void shouldThrowExceptionWhenSupplierDoesNotExist() {

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.empty());

        PurchaseOrderRequest request = new PurchaseOrderRequest(
                1L,
                List.of(
                        new PurchaseOrderItemRequest(
                                1L,
                                10,
                                new BigDecimal("500.00")
                        )
                ),
                "Test order"
        );

        assertThrows(
                SupplierNotFoundException.class,
                () -> purchaseOrderService.createPurchaseOrder(
                        request,
                        "admin@test.com"
                )
        );

        verifyNoInteractions(userRepository);
        verifyNoInteractions(purchaseOrderRepository);
    }

    @Test
    void shouldThrowExceptionWhenSupplierIsInactive() {

        Supplier supplier = mock(Supplier.class);

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));

        when(supplier.isActive()).thenReturn(false);

        PurchaseOrderRequest request = new PurchaseOrderRequest(
                1L,
                List.of(new PurchaseOrderItemRequest(
                        1L, 10, new BigDecimal("500.00")
                )),
                "Test order"
        );

        assertThrows(
                InvalidPurchaseOrderException.class,
                () -> purchaseOrderService.createPurchaseOrder(
                        request, "admin@test.com"
                )
        );

        verifyNoInteractions(userRepository);
        verifyNoInteractions(purchaseOrderRepository);
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {

        Supplier supplier = mock(Supplier.class);
        AppUser user = mock(AppUser.class);

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));
        when(supplier.isActive()).thenReturn(true);

        when(userRepository.findByEmailIgnoreCase("admin@test.com"))
                .thenReturn(Optional.of(user));

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        PurchaseOrderRequest request = new PurchaseOrderRequest(
                1L,
                List.of(new PurchaseOrderItemRequest(
                        1L, 10, new BigDecimal("500.00")
                )),
                "Test order"
        );

        assertThrows(
                ProductNotFoundException.class,
                () -> purchaseOrderService.createPurchaseOrder(
                        request, "admin@test.com"
                )
        );

        verify(purchaseOrderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenProductIsInactive() {

        Supplier supplier = mock(Supplier.class);
        AppUser user = mock(AppUser.class);
        Product product = mock(Product.class);

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));
        when(supplier.isActive()).thenReturn(true);

        when(userRepository.findByEmailIgnoreCase("admin@test.com"))
                .thenReturn(Optional.of(user));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));
        when(product.isActive()).thenReturn(false);
        when(product.getName()).thenReturn("Keyboard");

        PurchaseOrderRequest request = new PurchaseOrderRequest(
                1L,
                List.of(new PurchaseOrderItemRequest(
                        1L, 10, new BigDecimal("500.00")
                )),
                "Test order"
        );

        assertThrows(
                InvalidPurchaseOrderException.class,
                () -> purchaseOrderService.createPurchaseOrder(
                        request, "admin@test.com"
                )
        );

        verify(purchaseOrderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenPurchaseOrderContainsDuplicateProducts() {

        Supplier supplier = mock(Supplier.class);
        AppUser user = mock(AppUser.class);
        Product product = mock(Product.class);

        when(supplierRepository.findById(1L))
                .thenReturn(Optional.of(supplier));
        when(supplier.isActive()).thenReturn(true);

        when(userRepository.findByEmailIgnoreCase("admin@test.com"))
                .thenReturn(Optional.of(user));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));
        when(product.isActive()).thenReturn(true);


        PurchaseOrderRequest request = new PurchaseOrderRequest(
                1L,
                List.of(
                        new PurchaseOrderItemRequest(
                                1L, 10, new BigDecimal("500.00")
                        ),
                        new PurchaseOrderItemRequest(
                                1L, 5, new BigDecimal("500.00")
                        )
                ),
                "Test order"
        );

        assertThrows(
                InvalidPurchaseOrderException.class,
                () -> purchaseOrderService.createPurchaseOrder(
                        request, "admin@test.com"
                )
        );

        verify(purchaseOrderRepository, never()).save(any());
    }
    @Test
    void shouldReturnPurchaseOrderById() {

        PurchaseOrder purchaseOrder = mock(PurchaseOrder.class);
        Supplier supplier = mock(Supplier.class);
        AppUser user = mock(AppUser.class);

        when(purchaseOrderRepository.findById(1L))
                .thenReturn(Optional.of(purchaseOrder));

        when(purchaseOrder.getItems()).thenReturn(List.of());
        when(purchaseOrder.getSupplier()).thenReturn(supplier);
        when(purchaseOrder.getCreatedBy()).thenReturn(user);
        when(purchaseOrder.getId()).thenReturn(1L);
        when(purchaseOrder.getTotalAmount()).thenReturn(new BigDecimal("5000.00"));
        when(purchaseOrder.getStatus()).thenReturn(PurchaseOrderStatus.ORDERED);

        when(supplier.getId()).thenReturn(1L);
        when(supplier.getName()).thenReturn("ABC Suppliers");

        when(user.getId()).thenReturn(1L);
        when(user.getName()).thenReturn("Admin");

        PurchaseOrderResponse response =
                purchaseOrderService.getPurchaseOrderById(1L);

        assertEquals(1L, response.id());
        assertEquals("ABC Suppliers", response.supplierName());
        assertEquals(new BigDecimal("5000.00"), response.totalAmount());
    }

    @Test
    void shouldThrowExceptionWhenPurchaseOrderDoesNotExist() {

        when(purchaseOrderRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                PurchaseOrderNotFoundException.class,
                () -> purchaseOrderService.getPurchaseOrderById(99L)
        );
    }

    @Test
    void shouldReceivePurchaseOrderAndIncreaseProductStock() {

        PurchaseOrder purchaseOrder = mock(PurchaseOrder.class);
        PurchaseOrderItem item = mock(PurchaseOrderItem.class);
        Product product = mock(Product.class);
        Supplier supplier = mock(Supplier.class);
        AppUser user = mock(AppUser.class);

        when(purchaseOrderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(purchaseOrder));

        when(purchaseOrder.getStatus())
                .thenReturn(PurchaseOrderStatus.ORDERED);

        when(purchaseOrder.getItems())
                .thenReturn(List.of(item));

        when(item.getProduct()).thenReturn(product);
        when(item.getQuantity()).thenReturn(10);

        when(product.getQuantityInStock()).thenReturn(15);
        when(product.getId()).thenReturn(1L);
        when(product.getName()).thenReturn("Keyboard");
        when(product.getSku()).thenReturn("KEY-001");

        when(purchaseOrder.getSupplier()).thenReturn(supplier);
        when(purchaseOrder.getCreatedBy()).thenReturn(user);
        when(purchaseOrder.getId()).thenReturn(1L);
        when(purchaseOrder.getTotalAmount()).thenReturn(new BigDecimal("5000.00"));

        when(supplier.getId()).thenReturn(1L);
        when(supplier.getName()).thenReturn("ABC Suppliers");

        when(user.getId()).thenReturn(1L);
        when(user.getName()).thenReturn("Admin");

        when(purchaseOrderRepository.save(purchaseOrder))
                .thenReturn(purchaseOrder);

        PurchaseOrderResponse response =
                purchaseOrderService.receivePurchaseOrder(1L);

        verify(product).setQuantityInStock(25);
        verify(productRepository).save(product);

        verify(purchaseOrder).setStatus(PurchaseOrderStatus.RECEIVED);

        assertEquals(PurchaseOrderStatus.ORDERED, response.status());
    }

    @Test
    void shouldRejectReceivingAlreadyReceivedPurchaseOrder() {

        PurchaseOrder purchaseOrder = mock(PurchaseOrder.class);

        when(purchaseOrderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(purchaseOrder));

        when(purchaseOrder.getStatus())
                .thenReturn(PurchaseOrderStatus.RECEIVED);

        assertThrows(
                InvalidPurchaseOrderException.class,
                () -> purchaseOrderService.receivePurchaseOrder(1L)
        );

        verifyNoInteractions(productRepository);
        verify(purchaseOrderRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenReceivingNonexistentPurchaseOrder() {

        when(purchaseOrderRepository.findByIdForUpdate(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                PurchaseOrderNotFoundException.class,
                () -> purchaseOrderService.receivePurchaseOrder(99L)
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldCancelPurchaseOrderSuccessfully() {

        PurchaseOrder purchaseOrder = mock(PurchaseOrder.class);
        Supplier supplier = mock(Supplier.class);
        AppUser user = mock(AppUser.class);

        when(purchaseOrderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(purchaseOrder));

        when(purchaseOrder.getStatus())
                .thenReturn(PurchaseOrderStatus.ORDERED);

        when(purchaseOrder.getItems()).thenReturn(List.of());

        when(purchaseOrder.getSupplier()).thenReturn(supplier);
        when(purchaseOrder.getCreatedBy()).thenReturn(user);

        when(purchaseOrder.getId()).thenReturn(1L);
        when(purchaseOrder.getTotalAmount())
                .thenReturn(new BigDecimal("5000.00"));

        when(supplier.getId()).thenReturn(1L);
        when(supplier.getName()).thenReturn("ABC Suppliers");

        when(user.getId()).thenReturn(1L);
        when(user.getName()).thenReturn("Admin");

        when(purchaseOrderRepository.save(purchaseOrder))
                .thenReturn(purchaseOrder);

        PurchaseOrderResponse response =
                purchaseOrderService.cancelPurchaseOrder(1L);

        verify(purchaseOrder).setStatus(PurchaseOrderStatus.CANCELLED);

        verify(purchaseOrderRepository).save(purchaseOrder);

        assertEquals(1L, response.id());
    }

    @Test
    void shouldRejectCancellingReceivedPurchaseOrder() {

        PurchaseOrder purchaseOrder = mock(PurchaseOrder.class);

        when(purchaseOrderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(purchaseOrder));

        when(purchaseOrder.getStatus())
                .thenReturn(PurchaseOrderStatus.RECEIVED);

        assertThrows(
                InvalidPurchaseOrderException.class,
                () -> purchaseOrderService.cancelPurchaseOrder(1L)
        );

        verify(purchaseOrderRepository, never()).save(any());
    }

    @Test
    void shouldRejectCancellingAlreadyCancelledPurchaseOrder() {

        PurchaseOrder purchaseOrder = mock(PurchaseOrder.class);

        when(purchaseOrderRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(purchaseOrder));

        when(purchaseOrder.getStatus())
                .thenReturn(PurchaseOrderStatus.CANCELLED);

        assertThrows(
                InvalidPurchaseOrderException.class,
                () -> purchaseOrderService.cancelPurchaseOrder(1L)
        );

        verify(purchaseOrderRepository, never()).save(any());
    }
}