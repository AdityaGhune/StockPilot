package com.stockpilot.backend.controller;


import com.stockpilot.backend.dto.purchaseOrder.PurchaseOrderRequest;
import com.stockpilot.backend.dto.purchaseOrder.PurchaseOrderResponse;
import com.stockpilot.backend.service.PurchaseOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    public PurchaseOrderController(PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }

    @PostMapping
    public ResponseEntity<PurchaseOrderResponse> createPurchaseOrder(
            @Valid @RequestBody PurchaseOrderRequest request, Principal principal
            ){
            PurchaseOrderResponse response = purchaseOrderService.createPurchaseOrder(
                    request,
                    principal.getName()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<PurchaseOrderResponse>> getAllOrders(){
        return ResponseEntity.ok(purchaseOrderService.getAllPurchaseOrder());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PurchaseOrderResponse> getPurchaseOrderById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                purchaseOrderService.getPurchaseOrderById(id)
        );
    }

    @PatchMapping("/{id}/receive")
    public ResponseEntity<PurchaseOrderResponse> receivePurchaseOrder(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                purchaseOrderService.receivePurchaseOrder(id)
        );
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<PurchaseOrderResponse> cancelPurchaseOrder(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                purchaseOrderService.cancelPurchaseOrder(id)
        );
    }
}
