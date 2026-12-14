
package com.stockpilot.backend.dto;

import java.math.BigDecimal;

public record ProductResponse(

        Long id,
        String name,
        String sku,
        String description,
        BigDecimal purchasePrice,
        BigDecimal sellingPrice,
        Integer quantityInStock,
        Integer reorderLevel,
        boolean active,
        Long categoryId,
        String categoryName

) {
}
