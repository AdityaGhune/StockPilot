package com.stockpilot.backend.dto;

import java.math.BigDecimal;

public record LowStockProductResponse(
        Long id,
        String name,
        String sku,
        Integer quantityInStock,
        Integer reorderLevel,
        BigDecimal sellingPrice
) {
}
