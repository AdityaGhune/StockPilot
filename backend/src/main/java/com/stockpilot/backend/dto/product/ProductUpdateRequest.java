package com.stockpilot.backend.dto.product;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductUpdateRequest(

        @NotBlank(message = "Product name is required")
        @Size(max = 150)
        String name,

        @NotBlank(message = "SKU is required")
        @Size(max = 50)
        String sku,

        @Size(max = 1000)
        String description,

        @NotNull(message = "Purchase price is required")
        @DecimalMin(value = "0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal purchasePrice,

        @NotNull(message = "Selling price is required")
        @DecimalMin(value = "0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal sellingPrice,

        @NotNull(message = "Category ID is required")
        @Positive
        Long categoryId,

        @NotNull(message = "Reorder level is required")
        @PositiveOrZero
        Integer reorderLevel

) {
}
