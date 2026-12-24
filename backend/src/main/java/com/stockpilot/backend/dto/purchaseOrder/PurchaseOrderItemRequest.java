package com.stockpilot.backend.dto.purchaseOrder;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PurchaseOrderItemRequest(

        @NotNull(message = "Product ID is required")
        @Positive(message = "Product ID must be positive")
        Long productId,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        Integer quantity,

        @NotNull(message = "Unit cost is required")
        @DecimalMin(value = "0.01", message = "Unit cost must be greater than zero")
        @Digits(integer = 10, fraction = 2)
        BigDecimal unitCost

) {}