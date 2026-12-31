package com.stockpilot.backend.controller;


import com.stockpilot.backend.dto.SalesOrder.SalesOrderRequest;
import com.stockpilot.backend.dto.SalesOrder.SalesOrderResponse;
import com.stockpilot.backend.service.SalesOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.security.Principal;
import java.util.List;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/sales-orders")
public class SalesOrderController {

    private final SalesOrderService salesOrderService;

    public SalesOrderController(SalesOrderService salesOrderService) {
        this.salesOrderService = salesOrderService;
    }

    @PostMapping
    public ResponseEntity<SalesOrderResponse> createSalesOrder(
            @Valid @RequestBody SalesOrderRequest request,
            Principal principal
    ){
        SalesOrderResponse response = salesOrderService.createSalesOrder(request, principal.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<SalesOrderResponse>> getAllSalesOrders(){
        return ResponseEntity.ok(salesOrderService.getAllSalesOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalesOrderResponse> getSalesOrderById(@PathVariable  Long id){
        return ResponseEntity.ok(
                salesOrderService.getSalesOrderById(id)
        );
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<SalesOrderResponse> completeSalesOrder(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                salesOrderService.completeSalesOrder(id)
        );
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<SalesOrderResponse> cancelSalesOrder(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                salesOrderService.cancelSalesOrder(id)
        );
    }
}
