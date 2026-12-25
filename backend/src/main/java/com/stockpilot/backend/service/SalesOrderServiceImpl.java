package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.SalesOrder.SalesOrderItemRequest;
import com.stockpilot.backend.dto.SalesOrder.SalesOrderItemResponse;
import com.stockpilot.backend.dto.SalesOrder.SalesOrderRequest;
import com.stockpilot.backend.dto.SalesOrder.SalesOrderResponse;
import com.stockpilot.backend.entity.*;
import com.stockpilot.backend.exception.CustomerNotFoundException;
import com.stockpilot.backend.exception.InvalidSalesOrderException;
import com.stockpilot.backend.exception.ProductNotFoundException;
import com.stockpilot.backend.exception.SalesOrderNotFoundException;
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
public class SalesOrderServiceImpl implements SalesOrderService{

    private final SalesOrderRespository salesOrderRespository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final StockMovementRepository stockMovementRepository;

    public SalesOrderServiceImpl(SalesOrderRespository salesOrderRespository, CustomerRepository customerRepository, ProductRepository productRepository, UserRepository userRepository, StockMovementRepository stockMovementRepository) {
        this.salesOrderRespository = salesOrderRespository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    public SalesOrderResponse mapToResponse(SalesOrder salesOrder){
        List<SalesOrderItemResponse> itemResponses =
                salesOrder.getItems()
                        .stream()
                        .map(item -> new SalesOrderItemResponse(
                                item.getId(),
                                item.getProduct().getId(),
                                item.getProduct().getName(),
                                item.getProduct().getSku(),
                                item.getQuantity(),
                                item.getUnitPrice(),
                                item.getLineTotal()
                        ))
                        .toList();

        return new SalesOrderResponse(
                salesOrder.getId(),
                salesOrder.getCustomer().getId(),
                salesOrder.getCustomer().getName(),
                salesOrder.getCreatedBy().getId(),
                salesOrder.getCreatedBy().getName(),
                salesOrder.getOrderDate(),
                salesOrder.getStatus(),
                salesOrder.getTotalAmount(),
                salesOrder.getNotes(),
                itemResponses
        );
    }

    @Override
    public SalesOrderResponse createSalesOrder(SalesOrderRequest request, String createdByEmail) {

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(()->new CustomerNotFoundException(
                        "Customer not found with ID: " + request.customerId()
                ));

        if (!customer.isActive()){
            throw new InvalidSalesOrderException(
                    "Cannot create sales order for inactive customer"
            );
        }

        AppUser createdBy = userRepository.findByEmailIgnoreCase(createdByEmail)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Authenticated user not found"
                        )
                );
        SalesOrder salesOrder = new SalesOrder(
                customer,
                createdBy,
                LocalDateTime.now(),
                SalesOrderStatus.CREATED,
                request.notes()
        );

        BigDecimal totalAmount = BigDecimal.ZERO;

        List<SalesOrderItem> items = new ArrayList<>();

        Set<Long> processedProductIds = new HashSet<>();

        for (SalesOrderItemRequest itemRequest : request.items()) {

            if (!processedProductIds.add(itemRequest.productId())) {
                throw new InvalidSalesOrderException(
                        "Duplicate product ID in sales order: "
                                + itemRequest.productId()
                );
            }

            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() ->
                            new ProductNotFoundException(
                                    "Product not found with ID: "
                                            + itemRequest.productId()
                            )
                    );

            if (!product.isActive()) {
                throw new InvalidSalesOrderException(
                        "Cannot sell inactive product: " + product.getName()
                );
            }

            BigDecimal unitPrice = product.getSellingPrice();

            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.quantity()));

            SalesOrderItem item = new SalesOrderItem(
                    salesOrder,
                    product,
                    itemRequest.quantity(),
                    unitPrice,
                    lineTotal
            );

            items.add(item);

            totalAmount = totalAmount.add(lineTotal);
        }

        salesOrder.setItems(items);
        salesOrder.setTotalAmount(totalAmount);

        SalesOrder savedOrder = salesOrderRespository.save(salesOrder);

        return mapToResponse(savedOrder);
    }

    @Override
    public List<SalesOrderResponse> getAllSalesOrders() {
        return salesOrderRespository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public SalesOrderResponse getSalesOrderById(Long id) {
        SalesOrder salesOrder = salesOrderRespository.findById(id)
                .orElseThrow(() ->
                        new InvalidSalesOrderException(
                                "Sales order not found with ID: " + id
                        )
                );

        return mapToResponse(salesOrder);
    }

    @Override
    public SalesOrderResponse completeSalesOrder(Long id) {

        SalesOrder salesOrder = salesOrderRespository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new SalesOrderNotFoundException(
                                "Sales order not found with ID: " + id
                        )
                );
        if (salesOrder.getStatus() != SalesOrderStatus.CREATED){
            throw new InvalidSalesOrderException(
                    "Only CREATED sales orders can be completed"
            );
        }

        List<SalesOrderItem> items = salesOrder.getItems()
                .stream()
                .sorted((a,b)-> Long.compare(
                        a.getProduct().getId(),
                        b.getProduct().getId()
                ))
                .toList();

        for (SalesOrderItem item : items){
            Product product = productRepository
                    .findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() ->
                            new ProductNotFoundException(
                                    "Product not found with ID: "
                                            + item.getProduct().getId()
                            )
                    );
            if (product.getQuantityInStock() < item.getQuantity()) {
                throw new InvalidSalesOrderException(
                        "Insufficient stock for product: " + product.getName()
                );
            }

            product.setQuantityInStock(product.getQuantityInStock()- item.getQuantity());

            productRepository.save(product);

            StockMovement movement = new StockMovement(
                    product,
                    StockMovementType.OUT,
                    item.getQuantity(),
                    "SALES_ORDER",
                    salesOrder.getId(),
                    salesOrder.getCreatedBy(),
                    LocalDateTime.now(),
                    "Stock deducted from sales order"
            );

            stockMovementRepository.save(movement);
        }

        salesOrder.setStatus(SalesOrderStatus.COMPLETED);

        SalesOrder savedOrder = salesOrderRespository.save(salesOrder);

        return mapToResponse(savedOrder);

    }

    @Override
    public SalesOrderResponse cancelSalesOrder(Long id) {

        SalesOrder salesOrder =
                salesOrderRespository.findByIdForUpdate(id)
                        .orElseThrow(() ->
                                new SalesOrderNotFoundException(
                                        "Sales order not found with ID: " + id
                                )
                        );

        if (salesOrder.getStatus() != SalesOrderStatus.CREATED) {
            throw new InvalidSalesOrderException(
                    "Only CREATED sales orders can be cancelled"
            );
        }

        salesOrder.setStatus(SalesOrderStatus.CANCELLED);

        SalesOrder savedOrder =
                salesOrderRespository.save(salesOrder);

        return mapToResponse(savedOrder);
    }


}
