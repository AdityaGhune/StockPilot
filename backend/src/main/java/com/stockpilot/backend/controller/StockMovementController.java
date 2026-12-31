package com.stockpilot.backend.controller;

import com.stockpilot.backend.dto.StockMovementResponse;
import com.stockpilot.backend.service.StockMovementService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/stock-movement")
public class StockMovementController {

    private final StockMovementService stockMovementService;

    public StockMovementController(StockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    @GetMapping
    public ResponseEntity<List<StockMovementResponse>> getAllStockMovements(){
        return ResponseEntity.ok(
                stockMovementService.getAllStockMovements()
        );
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<StockMovementResponse>> getStockMovementsByProduct(
            @PathVariable Long productId
    ) {
        return ResponseEntity.ok(
                stockMovementService.getStockMovementsByProduct(productId)
        );
    }
}
