package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.purchaseOrder.PurchaseOrderItemRequest;
import com.stockpilot.backend.dto.purchaseOrder.PurchaseOrderItemResponse;
import com.stockpilot.backend.dto.purchaseOrder.PurchaseOrderRequest;
import com.stockpilot.backend.dto.purchaseOrder.PurchaseOrderResponse;
import com.stockpilot.backend.entity.*;
import com.stockpilot.backend.exception.InvalidPurchaseOrderException;
import com.stockpilot.backend.exception.ProductNotFoundException;
import com.stockpilot.backend.exception.PurchaseOrderNotFoundException;
import com.stockpilot.backend.exception.SupplierNotFoundException;
import com.stockpilot.backend.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class PurchaseOrderServiceImpl implements PurchaseOrderService{

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final StockMovementRepository stockMovementRepository;

    public PurchaseOrderServiceImpl(PurchaseOrderRepository purchaseOrderRepository, SupplierRepository supplierRepository, ProductRepository productRepository, UserRepository userRepository, StockMovementRepository stockMovementRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    private PurchaseOrderResponse mapToResponse(PurchaseOrder purchaseOrder){
        List<PurchaseOrderItemResponse> itemResponses =
                purchaseOrder.getItems()
                        .stream()
                        .map(item -> new PurchaseOrderItemResponse(
                                item.getId(),
                                item.getProduct().getId(),
                                item.getProduct().getName(),
                                item.getProduct().getSku(),
                                item.getQuantity(),
                                item.getUnitCost(),
                                item.getLineTotal()
                        )).toList();

        return new PurchaseOrderResponse(
                purchaseOrder.getId(),
                purchaseOrder.getSupplier().getId(),
                purchaseOrder.getSupplier().getName(),
                purchaseOrder.getCreatedBy().getId(),
                purchaseOrder.getCreatedBy().getName(),
                purchaseOrder.getOrderDate(),
                purchaseOrder.getStatus(),
                purchaseOrder.getTotalAmount(),
                purchaseOrder.getNotes(),
                itemResponses
        );
    }

    @Override
    public PurchaseOrderResponse createPurchaseOrder(PurchaseOrderRequest request, String createdByEmail) {

        Supplier supplier = supplierRepository.findById(request.supplierId())
                .orElseThrow(() ->
                        new SupplierNotFoundException(
                                "Supplier not found with ID: " + request.supplierId()
                        )
                );
        if (!supplier.isActive()) {
            throw new InvalidPurchaseOrderException("Cannot create an order for an inactive supplier");
        }

        AppUser createdBy = userRepository.findByEmailIgnoreCase(createdByEmail)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Authenticated user not found")
                );

        PurchaseOrder purchaseOrder = new PurchaseOrder(
                supplier,
                createdBy,
                LocalDateTime.now(),
                PurchaseOrderStatus.ORDERED,
                request.notes()
        );

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<PurchaseOrderItem> items = new ArrayList<>();
        Set<Long> processedProductIds = new HashSet<>();

        for (PurchaseOrderItemRequest itemRequest : request.items()){

            if(!processedProductIds.add(itemRequest.productId())){
                throw new InvalidPurchaseOrderException(
                        "Duplicate product ID in purchase order: " + itemRequest.productId()
                );
            }

            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() ->
                            new ProductNotFoundException(
                                    "Product not found with ID: " + itemRequest.productId())
                            );

            if (!product.isActive()){
                throw new InvalidPurchaseOrderException(
                        "Cannot order inactive product: " + product.getName()
                );
            }

            BigDecimal lineTotal=  itemRequest.unitCost()
                    .multiply(BigDecimal.valueOf(itemRequest.quantity()));

            PurchaseOrderItem item = new PurchaseOrderItem(
                    purchaseOrder,
                    product,
                    itemRequest.quantity(),
                    itemRequest.unitCost(),
                    lineTotal
            );

            items.add(item);
            totalAmount = totalAmount.add(lineTotal);
        }

        purchaseOrder.setItems(items);
        purchaseOrder.setTotalAmount(totalAmount);

        PurchaseOrder savedOrder = purchaseOrderRepository.save(purchaseOrder);

        return mapToResponse(savedOrder);
    }

    @Override
    public List<PurchaseOrderResponse> getAllPurchaseOrder() {
        return purchaseOrderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public PurchaseOrderResponse getPurchaseOrderById(Long id) {
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findById(id)
                .orElseThrow(() ->
                        new PurchaseOrderNotFoundException(
                                "Purchase order not found with ID: " + id
                        )
                );

        return mapToResponse(purchaseOrder);
    }

    @Override
    public PurchaseOrderResponse receivePurchaseOrder(Long id) {
       PurchaseOrder purchaseOrder = purchaseOrderRepository.findByIdForUpdate(id)
               .orElseThrow(() ->
                       new PurchaseOrderNotFoundException(
                               "Purchase order not found with ID: " + id
                       )
               );

       if(purchaseOrder.getStatus() != PurchaseOrderStatus.ORDERED){
           throw new InvalidPurchaseOrderException(
                   "Only ORDERED purchase orders can be received"
           );
       }

       for(PurchaseOrderItem item : purchaseOrder.getItems()){
           Product product = productRepository.findByIdForUpdate(item.getProduct().getId())
                   .orElseThrow(() -> new ProductNotFoundException(
                           "Product not found"
                   ));

           int previousStock = product.getQuantityInStock();

           int updatedStock = previousStock + item.getQuantity();

           product.setQuantityInStock(updatedStock);

           productRepository.save(product);

           StockMovement movement = new StockMovement(
                   product,
                   StockMovementType.IN,
                   item.getQuantity(),
                   "PURCHASE_ORDER",
                   purchaseOrder.getId(),
                   purchaseOrder.getCreatedBy(),
                   LocalDateTime.now(),
                   "Stock received from purchase order"
           );

           stockMovementRepository.save(movement);
       }

       purchaseOrder.setStatus(PurchaseOrderStatus.RECEIVED);

       PurchaseOrder savedOrder = purchaseOrderRepository.save(purchaseOrder);

       return mapToResponse(savedOrder);
    }

    @Override
    public PurchaseOrderResponse cancelPurchaseOrder(Long id) {
        PurchaseOrder purchaseOrder =
                purchaseOrderRepository.findByIdForUpdate(id)
                        .orElseThrow(() ->
                                new PurchaseOrderNotFoundException(
                                        "Purchase order not found with ID: " + id
                                )
                        );

        if (purchaseOrder.getStatus() != PurchaseOrderStatus.ORDERED) {
            throw new InvalidPurchaseOrderException(
                    "Only ORDERED purchase orders can be cancelled"
            );
        }

        purchaseOrder.setStatus(PurchaseOrderStatus.CANCELLED);

        PurchaseOrder savedOrder =
                purchaseOrderRepository.save(purchaseOrder);

        return mapToResponse(savedOrder);
    }
}
