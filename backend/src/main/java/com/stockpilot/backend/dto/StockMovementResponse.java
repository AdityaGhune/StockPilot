package com.stockpilot.backend.dto;

import com.stockpilot.backend.entity.StockMovementType;

import java.time.LocalDateTime;

public record StockMovementResponse(
        Long id,
        Long productId,
        String productName,
        String sku,
        StockMovementType movementType,
        Integer quantity,
        String referenceType,
        Long referenceId,
        Long createdById,
        String createdByName,
        LocalDateTime createdAt,
        String notes
) {
}